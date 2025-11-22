package ar.edu.utn.frba.dds.metaMapa.services.impl.solicitud;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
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
                            ISpamDetector spamDetector) {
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
        System.out.println("=== [SOLICITUD SERVICE - AGREGADOR] Crear Solicitud Eliminación ===");
        System.out.println("ID Hecho: " + solicitudDTO.getIdHecho());
        System.out.println("ID Contribuyente: " + solicitudDTO.getIdContribuyente());
        System.out.println("Motivo: " + solicitudDTO.getMotivoDeEliminacion());

        return this.hechoRepository.findById(solicitudDTO.getIdHecho())
                .switchIfEmpty(Mono.error(new HechoNotFoundException(solicitudDTO.getIdHecho())))
                .doOnNext(hecho -> System.out.println("Hecho encontrado: ID=" + hecho.getId()))
                // Permitir múltiples solicitudes de eliminación para el mismo hecho
                .flatMap(h -> Mono.fromCallable(() -> SolicitudMapper.toDomain(solicitudDTO, h))) // paso a dominio
                .doOnNext(solicitud -> System.out.println("Solicitud creada en dominio con ID Contribuyente: " + solicitud.getIdContribuyente()))
                .flatMap(this::loadContribuyenteAndApplyEstado); // cargar contribuyente y aplicar estado
    }

    private Mono<SolicitudDeEliminacionOutputDTO> loadContribuyenteAndApplyEstado(SolicitudDeEliminacion solicitud) {
        Long idContribuyente = solicitud.getIdContribuyente();

        if (idContribuyente == null) {
            System.out.println("Solicitud sin contribuyente (anónima)");
            return applyInitialEstadoAndReturnDTO(solicitud);
        }

        System.out.println("Buscando contribuyente en BD: ID=" + idContribuyente);
        Optional<Contribuyente> contribuyenteOpt = contribuyenteRepository.findById(idContribuyente);

        if (contribuyenteOpt.isPresent()) {
            Contribuyente contribuyente = contribuyenteOpt.get();
            solicitud.setContribuyente(contribuyente);
            // Asegurarnos de que el idContribuyente se preserve
            solicitud.setIdContribuyente(idContribuyente);
            System.out.println("Contribuyente cargado: ID=" + contribuyente.getContr_id() + ", Email=" + contribuyente.getEmail());
        } else {
            System.out.println("Contribuyente no encontrado en BD: ID=" + idContribuyente + " (solicitud con ID pero contribuyente no en BD)");
            // Asegurarnos de que el idContribuyente se preserve aunque el contribuyente no exista
            solicitud.setIdContribuyente(idContribuyente);
        }

        return applyInitialEstadoAndReturnDTO(solicitud);
    }

    public Mono<List<SolicitudDeEliminacionOutputDTO>> findAll() {
        System.out.println("=== [SOLICITUD SERVICE - AGREGADOR] Obtener Todas las Solicitudes ===");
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
        System.out.println("=== [SOLICITUD SERVICE - AGREGADOR] Buscar Solicitud por ID ===");
        System.out.println("ID Solicitud: " + id);
        return this.solicitudRepository.findById(id)
                .doOnNext(s -> System.out.println("olicitud encontrada: ID=" + s.getId() +
                                                 ", ID Hecho=" + s.getHecho().getId() +
                                                 ", Contribuyente=" + (s.getContribuyente() != null ? "ID=" + s.getContribuyente().getContr_id() : "null")))
                .map(s -> SolicitudMapper.toDTO(s, s.estadoReciente()))
                .switchIfEmpty(Mono.error(new RuntimeException("Solicitud no encontrada: ID=" + id)));
    }

    private Mono<Hecho> checkIfAlreadyRequested(Hecho hecho) {
        return this.solicitudRepository.findByHecho_Id(hecho.getId())
                .flatMap(s -> {
                    logger.warn("El Hecho con ID: {} ya ha solicitado de eliminación previamente ",
                            s.getHecho().getId());
                    return Mono.<Hecho>error(new HechoAlreadyRequested(s.getHecho().getId()));
                })
                .switchIfEmpty(Mono.just(hecho));
    @Override
    public Mono<List<SolicitudDeEliminacionOutputDTO>> findByAdmin(Long idAdmin) {
        System.out.println("=== [SOLICITUD SERVICE - AGREGADOR] Obtener Solicitudes por Administrador ===");
        System.out.println("ID Administrador: " + idAdmin);

        return cambioEstadoRepository.findByIdAdmin(idAdmin)
                .doOnNext(cambio -> System.out.println("  - CambioDeEstado encontrado: ID=" + cambio.getId() +
                        ", idAdmin=" + cambio.getIdAdmin() +
                        ", estado=" + cambio.getEstado() +
                        ", idSolicitud=" + (cambio.getSolicitud() != null ? cambio.getSolicitud().getId() : "null")))
                .map(CambioDeEstado::getSolicitud)
                .collectList()
                .doOnNext(solicitudes -> System.out.println("Total de cambios encontrados: " + solicitudes.size()))
                .map(solicitudes -> {
                    java.util.Set<Long> idsVistos = new java.util.HashSet<>();
                    java.util.List<SolicitudDeEliminacion> solicitudesUnicas = solicitudes.stream()
                            .filter(s -> {
                                if (s.getId() == null) return false;
                                if (idsVistos.contains(s.getId())) {
                                    return false;
                                }
                                idsVistos.add(s.getId());
                                return true;
                            })
                            .toList();

                    System.out.println("Total de solicitudes únicas gestionadas por admin " + idAdmin + ": " + solicitudesUnicas.size());
                    return solicitudesUnicas.stream()
                            .map(solicitud -> {
                                CambioDeEstado estadoReciente = solicitud.estadoReciente();
                                return SolicitudMapper.toDTO(solicitud, estadoReciente);
                            })
                            .toList();
                })
                .doOnNext(dtoList -> System.out.println(dtoList.size() + " solicitudes mapeadas a DTO"));
    }

    // Método comentado: ahora se permiten múltiples solicitudes de eliminación para el mismo hecho
    // private Mono<Hecho> checkIfAlreadyRequested(Hecho hecho) {
    //     System.out.println("Verificando si el hecho ya tiene solicitud...");
    //     return this.solicitudRepository.findByHecho_Id(hecho.getId())
    //             .doOnNext(s -> System.out.println(" Hecho ya tiene solicitud: ID Hecho=" + hecho.getId() + ", ID Solicitud=" + s.getId()))
    //             .flatMap(s ->
    //                     Mono.<Hecho>error(new HechoAlreadyRequested(s.getHecho().getId())))
    //             .switchIfEmpty(Mono.defer(() -> {
    //                 System.out.println("Hecho no tiene solicitud previa");
    //                 return Mono.just(hecho);
    //             }));
    // }

    private Mono<SolicitudDeEliminacionOutputDTO> applyInitialEstadoAndReturnDTO(SolicitudDeEliminacion solicitud) {
        System.out.println("🔍 Verificando si el motivo es spam...");
        boolean esSpam = spamDetector.esSpam(solicitud.getMotivoDeEliminacion());
        EstadoSolicitud estado = esSpam
                ? EstadoSolicitud.RECHAZADO_SPAM
                : EstadoSolicitud.PENDIENTE;

        System.out.println("Estado inicial: " + estado + (esSpam ? " (spam detectado)" : " (no es spam)"));

        CambioDeEstado cambio = CambioDeEstado.builder()
                .fechaCambio(LocalDateTime.now())
                .estado(estado)
                .solicitud(solicitud)
                .build();

        solicitud.agregarCambioDeEstado(cambio);

        System.out.println("Guardando solicitud en BD...");
        System.out.println("  - ID Hecho: " + solicitud.getHecho().getId());
        System.out.println("  - Contribuyente: " + (solicitud.getContribuyente() != null ? "ID=" + solicitud.getContribuyente().getContr_id() : "null"));
        System.out.println("  - Cambios de estado antes de guardar: " + solicitud.getCambiosDeEstado().size());
        System.out.println("  - Cambio a guardar: estado=" + cambio.getEstado() + ", fecha=" + cambio.getFechaCambio());

        // Guardamos la solicitud junto con el cambio persistido (se puede asi gracias al CASCADE)
        return solicitudRepository.save(solicitud)
                .doOnNext(s -> logger.info("Solicitud de eliminación guardada con ID: {}", s.getId()))
                .map(s -> SolicitudMapper.toDTO(s, cambio));
                .doOnNext(s -> {
                    System.out.println("Solicitud guardada exitosamente: ID=" + s.getId());
                    System.out.println("  - Cambios de estado después de guardar: " +
                                     (s.getCambiosDeEstado() != null ? s.getCambiosDeEstado().size() : 0));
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

}
