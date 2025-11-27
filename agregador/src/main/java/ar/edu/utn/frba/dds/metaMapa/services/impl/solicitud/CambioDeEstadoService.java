package ar.edu.utn.frba.dds.metaMapa.services.impl.solicitud;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.AlreadyCancelled;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.SolicitudNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICambioEstadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ISolicitudRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ICambioDeEstadoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.SolicitudMapper;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class CambioDeEstadoService implements ICambioDeEstadoService {
    private final ISolicitudRepository solicitudRepository;
    private final IFuenteService fuenteService;
    private final IHechoRepository hechoRepository;
    private final ICambioEstadoRepository cambioEstadoRepository;
    public static final Logger logger = LoggerFactory.getLogger(CambioDeEstadoService.class);

    public CambioDeEstadoService(ISolicitudRepository solicitudRepository,
                                 IFuenteService fuenteService,
                                 IHechoRepository hechoRepository,
                                 ICambioEstadoRepository cambioEstadoRepository) {
        this.solicitudRepository = solicitudRepository;
        this.fuenteService = fuenteService;
        this.hechoRepository = hechoRepository;
        this.cambioEstadoRepository = cambioEstadoRepository;
    }

    public Mono<SolicitudDeEliminacionOutputDTO> accept(Long idSolicitud, Long idAdmin) {
        return this.addState(idSolicitud, EstadoSolicitud.ACEPTADO, idAdmin)
                .flatMap(s ->
                        this.hechoRepository.setEliminadoTrue(s.getIdHecho())
                                .then(this.fuenteService.sendDeletedHechoToDinamica(s.getIdHecho())
                                        .onErrorResume(error -> {
                                            System.err.println("Error al notificar eliminación a dinámica, pero la solicitud fue aceptada: " + error.getMessage());
                                            return Mono.empty(); // Ignorar error y continuar
                                        })
                                        .thenReturn(s)));
    }

    public Mono<SolicitudDeEliminacionOutputDTO> decline(Long idSolicitud, Long idAdmin) {
        return this.addState(idSolicitud, EstadoSolicitud.CANCELADO, idAdmin);
    }

    private Mono<SolicitudDeEliminacionOutputDTO> addState(Long idSolicitud, EstadoSolicitud estado, Long idAdmin) {
        return this.solicitudRepository.findById(idSolicitud)
                .switchIfEmpty(Mono.error(new SolicitudNotFoundException(idSolicitud)))
                .flatMap(s ->
                        this.cambioEstadoRepository.findTopBySolicitud_IdOrderByFechaCambioDesc(idSolicitud)
                                .flatMap(c -> {
                                    if(c.getEstado().equals(EstadoSolicitud.CANCELADO) || c.getEstado().equals(EstadoSolicitud.RECHAZADO_SPAM)) {
                                        return Mono.error(new AlreadyCancelled("¡La solicitud: " + idSolicitud + " ya ha sido cancelada o rechazada"));
                                    }
                                    System.out.println("Solicitud: " + idSolicitud);
                                    return Mono.just(s);
                                })
                                .switchIfEmpty(Mono.just(s)))
                .flatMap(s -> {
                    CambioDeEstado estadoNuevo = CambioDeEstado.builder()
                                    .estado(estado)
                                    .fechaCambio(LocalDateTime.now())
                                    .solicitud(s)
                                    .administrador(idAdmin)
                                    .build();
                    s.agregarCambioDeEstado(estadoNuevo);
                    return this.cambioEstadoRepository.save(estadoNuevo)
                            .doOnNext(c -> logger.info("La solicitud de eliminacion con ID: {} ha sido actualizada al estado: {}", idSolicitud, c.getEstado()))
                            .map(c -> SolicitudMapper.toDTO(s, c));
                }
                );
    }




}
