package ar.edu.utn.frba.dds.metaMapa.services.impl.solicitud;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoAlreadyRequested;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.spam.interfaz.ISpamDetector;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.personas.JpaContribuyenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICambioEstadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ISolicitudRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.SolicitudMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SolicitudService implements ISolicitudService {

    private final ISolicitudRepository solicitudRepository;
    private final IHechoRepository hechoRepository;
    private final ISpamDetector spamDetector;
    private static final Logger logger = LoggerFactory.getLogger(SolicitudService.class);
    private final ICambioEstadoRepository cambioEstadoRepository;
    private final JpaContribuyenteRepository contribuyenteRepository;

    public SolicitudService(ISolicitudRepository solicitudRepository,
                            IHechoRepository hechoRepository,
                            ISpamDetector spamDetector,
                            ICambioEstadoRepository cambioEstadoRepository,
                            JpaContribuyenteRepository contribuyenteRepository) {
        this.solicitudRepository = solicitudRepository;
        this.hechoRepository = hechoRepository;
        this.spamDetector = spamDetector;
        this.cambioEstadoRepository = cambioEstadoRepository;
        this.contribuyenteRepository = contribuyenteRepository;
        SolicitudDeEliminacion.caracteresMinimos = 20; // Solo de chequeo en pruebas
    }

    @Override
    public Mono<SolicitudDeEliminacionOutputDTO> create(SolicitudDeEliminacionInputDTO solicitudDTO) {
        logger.info("Creando solicitud de eliminación para el Hecho: {}", solicitudDTO.getIdHecho());
            return this.hechoRepository.findById(solicitudDTO.getIdHecho())
                    .switchIfEmpty(Mono.error(new HechoNotFoundException(solicitudDTO.getIdHecho())))
                    .flatMap(this::checkIfAlreadyRequested) // chequeo si ya fue solicitado
                    .flatMap(h -> Mono.fromCallable(() -> SolicitudMapper.toDomain(solicitudDTO, h))) // paso a dominio
                    .flatMap(this::applyInitialEstadoAndReturnDTO)
                    .doOnNext(s -> logger.info("Solicitud con ID: {} ha sido guardada", s.getIdSolicitud()));
    }

    public Mono<List<SolicitudDeEliminacionOutputDTO>> findAll() {
        return solicitudRepository.findAll()
                .doOnNext(lista -> System.out.println("Total de solicitudes encontradas: " + lista.size()))
                .map(lista -> lista.stream()
                        .map(solicitud -> {
                            System.out.println("  - Procesando solicitud ID=" + solicitud.getId() +
                                             ", ID Hecho=" + solicitud.getHecho().getId() +
                                             ", Contribuyente=" + (solicitud.getContribuyente() != null ? "ID=" + solicitud.getContribuyente().getContr_id() : "null"));
                            CambioDeEstado estadoReciente = solicitud.estadoReciente();
                            if (estadoReciente == null) {
                                System.err.println("⚠️ Advertencia: Solicitud ID=" + solicitud.getId() +
                                                " no tiene cambios de estado. Total cambios: " +
                                                (solicitud.getCambiosDeEstado() != null ? solicitud.getCambiosDeEstado().size() : 0));
                            } else {
                                System.out.println("    Estado reciente: " + estadoReciente.getEstado() +
                                                " (fecha: " + estadoReciente.getFechaCambio() + ")");
                            }
                            return SolicitudMapper.toDTO(solicitud, estadoReciente);
                        })
                        .toList()
                )
                .doOnNext(dtoList -> System.out.println( dtoList.size() + " solicitudes mapeadas a DTO"));
    }

    @Override
    public Mono<SolicitudDeEliminacionOutputDTO> findById(Long id){
        return this.solicitudRepository.findById(id).map(s -> SolicitudMapper.toDTO(s, s.estadoReciente()));
    }

    private Mono<Hecho> checkIfAlreadyRequested(Hecho hecho) {
        return this.solicitudRepository.findByHecho_Id(hecho.getId())
                .flatMap(s -> {
                    logger.warn("El Hecho con ID: {} ya ha solicitado de eliminación previamente ",
                            s.getHecho().getId());
                    return Mono.<Hecho>error(new HechoAlreadyRequested(s.getHecho().getId()));
                })
                .switchIfEmpty(Mono.just(hecho));
    }

    private Mono<SolicitudDeEliminacionOutputDTO> applyInitialEstadoAndReturnDTO(SolicitudDeEliminacion solicitud) {
        EstadoSolicitud estado = spamDetector.esSpam(solicitud.getMotivoDeEliminacion())
                ? EstadoSolicitud.RECHAZADO_SPAM
                : EstadoSolicitud.PENDIENTE;

        CambioDeEstado cambio = CambioDeEstado.builder()
                .fechaCambio(LocalDateTime.now())
                .estado(estado)
                .solicitud(solicitud)
                .build();

        solicitud.agregarCambioDeEstado(cambio);

        // Guardamos la solicitud junto con el cambio persistido (se puede asi gracias al CASCADE)
        return solicitudRepository.save(solicitud)
                .doOnNext(s -> logger.info("Solicitud de eliminación guardada con ID: {}", s.getId()))
                .map(s -> SolicitudMapper.toDTO(s, cambio));
    }

}
