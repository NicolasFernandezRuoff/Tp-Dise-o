package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ISolicitudesService {
    Flux<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacion();
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes();

    Mono<SolicitudDeModificacionDTO> buscarSolicitudPorId(Long idSolicitud);
    Mono<SolicitudDeEliminacionDTO> buscarSolicitudPorIdEliminacion(Long idSolicitud);

    Mono<SolicitudDeModificacionDTO> aprobarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador);

    Mono<SolicitudDeModificacionDTO> aprobarSolicitudEliminacion(Long idSolicitud);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudEliminacion(Long idSolicitud);

}
