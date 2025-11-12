package ar.edu.utn.frba.dds.metaMapa.service.interfaces;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ISolicitudesService {
    Flux<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacion();
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes(Long idContribuyente);
    Flux<SolicitudDeModificacionDTO> obtenerTodasLasSolicitudes(Long idAdministrador);

    Mono<SolicitudDeModificacionDTO> buscarSolicitudPorId(Long idSolicitud, Long idContribuyente);
    Mono<SolicitudDeModificacionDTO> buscarSolicitudPorIdComoAdmin(Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeEliminacionDTO> buscarSolicitudPorIdEliminacion(Long idSolicitud);

    Mono<SolicitudDeModificacionDTO> aprobarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> aceptarConSugerencia(Long idFuente, Long idSolicitud, Long idAdministrador, SolicitudDeModificacionDTO solicitudSugerida);

    Mono<SolicitudDeModificacionDTO> aprobarSolicitudEliminacion(Long idSolicitud);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudEliminacion(Long idSolicitud);

    Mono<SolicitudDeEliminacionDTO> crearSolicitudEliminacion(SolicitudDeEliminacionDTO solicitudDeEliminacionDTO);
    Mono<Void> crearSolicitudDeModificacion (SolicitudDeModificacionDTO solicitudDeModificacionDTO);

}


 */