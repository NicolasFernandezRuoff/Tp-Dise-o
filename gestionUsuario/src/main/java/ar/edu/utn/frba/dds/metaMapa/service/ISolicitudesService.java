package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ISolicitudesService {
    Flux<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacion();
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes();
    Mono<SolicitudDeModificacionDTO> buscarSolicitudPorId(Long idSolicitud);
    Mono<SolicitudDeModificacionDTO> aprobarSolicitud(Long idFuente, Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitud(Long idFuente, Long idSolicitud, Long idAdministrador);
}
