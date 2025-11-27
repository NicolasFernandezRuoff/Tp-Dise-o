package ar.edu.utn.frba.dds.metaMapa.services.impl.solicitud;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.SolicitudNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.spam.interfaz.ISpamDetector;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICambioEstadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ISolicitudRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.SolicitudMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SolicitudService implements ISolicitudService {

    private final ISolicitudRepository solicitudRepository;
    private final IHechoRepository hechoRepository;
    private final ISpamDetector spamDetector;
    private static final Logger logger = LoggerFactory.getLogger(SolicitudService.class);
    private final ICambioEstadoRepository cambioEstadoRepository;

    public SolicitudService(ISolicitudRepository solicitudRepository,
                            IHechoRepository hechoRepository,
                            ISpamDetector spamDetector,
                            ICambioEstadoRepository cambioEstadoRepository) {
        this.solicitudRepository = solicitudRepository;
        this.hechoRepository = hechoRepository;
        this.spamDetector = spamDetector;
        this.cambioEstadoRepository = cambioEstadoRepository;
        SolicitudDeEliminacion.caracteresMinimos = 20; // Solo de chequeo en pruebas
    }

    @Override
    public Mono<SolicitudDeEliminacionOutputDTO> create(SolicitudDeEliminacionInputDTO solicitudDTO) {
        logger.info("[Agregación.SolicitudService] Creando Solicitud de Eliminacion para el Hecho con ID: {}", solicitudDTO.getIdHecho());
        return this.hechoRepository.findById(solicitudDTO.getIdHecho())
                .switchIfEmpty(Mono.error(new HechoNotFoundException(solicitudDTO.getIdHecho())))
                // Permitir múltiples solicitudes de eliminación para el mismo hecho
                .flatMap(h -> Mono.fromCallable(() -> SolicitudMapper.toDomain(solicitudDTO, h))) // paso a dominio
                .flatMap(this::applyInitialEstadoAndReturnDTO); // aplicar estado
    }

    public Flux<SolicitudDeEliminacionOutputDTO> findAll() {
        return solicitudRepository.findAll()
                .collectList()
                .map(lista -> lista.stream()
                        .map(solicitud -> {
                            CambioDeEstado estadoReciente = solicitud.estadoReciente();
                            if (estadoReciente == null) logger.warn("[Agregación.SolicitudService] La solicitud con ID: {} no tiene Estado", solicitud.getId());

                            return SolicitudMapper.toDTO(solicitud, estadoReciente);
                        })
                        .toList()
                ).flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<SolicitudDeEliminacionOutputDTO> findById(Long id){
        return this.solicitudRepository.findById(id)
                .map(s -> SolicitudMapper.toDTO(s, s.estadoReciente()))
                .switchIfEmpty(Mono.error(new SolicitudNotFoundException(id)));
    }

    @Override
    public Flux<SolicitudDeEliminacionOutputDTO> findAllSolicitudesBy(Long idContribuyente) {
        return solicitudRepository.findAllByIdContribuyente(idContribuyente)
                .map(s -> SolicitudMapper.toDTO(s, s.estadoReciente()));
    }

    @Override
    public Flux<SolicitudDeEliminacionOutputDTO> findAllGestionadasPor(Long idAdmin) {
        logger.info("[Agregación.SolicitudService] El Admin con ID: {} pidió ver sus solicitudes gestionadas", idAdmin);
        return cambioEstadoRepository.findByIdAdmin(idAdmin)
                .map(CambioDeEstado::getSolicitud)
                .collectList()
                .map(solicitudes -> {
                    Set<Long> idsVistos = new HashSet<>();
                    List<SolicitudDeEliminacion> solicitudesUnicas = solicitudes.stream()
                            .filter(s -> {
                                if (s.getId() == null) return false;
                                if (idsVistos.contains(s.getId())) {
                                    return false;
                                }
                                idsVistos.add(s.getId());
                                return true;
                            })
                            .toList();

                    logger.info("[Agregación.SolicitudService] Total de solicitudes únicas gestionadas por admin {}: {}", idAdmin, solicitudesUnicas.size());
                    return solicitudesUnicas.stream()
                            .map(solicitud -> {
                                CambioDeEstado estadoReciente = solicitud.estadoReciente();
                                return SolicitudMapper.toDTO(solicitud, estadoReciente);
                            })
                            .toList();
                })
                .flatMapMany(Flux::fromIterable);
    }


    private Mono<SolicitudDeEliminacionOutputDTO> applyInitialEstadoAndReturnDTO(SolicitudDeEliminacion solicitud) {
        boolean esSpam = spamDetector.esSpam(solicitud.getMotivoDeEliminacion());
        EstadoSolicitud estado = esSpam
                ? EstadoSolicitud.RECHAZADO_SPAM
                : EstadoSolicitud.PENDIENTE;

        logger.info("[Agregación.SolicitudService] Estado inicial: {}{}", estado, esSpam ? " (spam detectado)" : " (no es spam)");

        CambioDeEstado cambio = CambioDeEstado.builder()
                .fechaCambio(LocalDateTime.now())
                .estado(estado)
                .solicitud(solicitud)
                .build();

        solicitud.agregarCambioDeEstado(cambio);

        // Guardamos la solicitud junto con el cambio persistido (se puede asi gracias al CASCADE)
        return solicitudRepository.save(solicitud)
                .doOnNext(s -> {
                    logger.info("[Agregación.SolicitudService] Solicitud con ID: {} ha sido guardada por el Contribuyente con ID: {}", s.getId(), s.getIdContribuyente());
                    if (s.getCambiosDeEstado() != null && !s.getCambiosDeEstado().isEmpty()) {
                        System.out.println("  - Primer cambio: " + s.getCambiosDeEstado().get(0).getEstado() +
                                         " (fecha: " + s.getCambiosDeEstado().get(0).getFechaCambio() + ")");
                    }
                })
                .map(s -> {
                    // Usar el estado reciente de la solicitud guardada para asegurar que se cargue desde BD
                    CambioDeEstado estadoReciente = s.estadoReciente();
                    if (estadoReciente == null) {
                        System.err.println(" Advertencia: Solicitud guardada pero sin cambios de estado. Usando el cambio inicial.");
                        System.err.println("  - Total cambios en memoria: " +
                                         (s.getCambiosDeEstado() != null ? s.getCambiosDeEstado().size() : 0));
                        estadoReciente = cambio;
                    }
                    SolicitudDeEliminacionOutputDTO dto = SolicitudMapper.toDTO(s, estadoReciente);
                    System.out.println("DTO creado: ID Solicitud=" + dto.getIdSolicitud() +
                                     ", ID Contribuyente=" + dto.getIdContribuyente() +
                                     ", Estado=" + (estadoReciente != null ? estadoReciente.getEstado() : "null"));
                    return dto;
                });
    }

    @Override
    public Flux<SolicitudDeEliminacionOutputDTO> findAllSolicitudesPendientes() {
        return this.solicitudRepository.findByEstadoActual(EstadoSolicitud.PENDIENTE)
                .map(s -> SolicitudMapper.toDTO(s, s.estadoReciente()));
    }

}
