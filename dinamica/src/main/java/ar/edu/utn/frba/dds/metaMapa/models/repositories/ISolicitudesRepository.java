package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ISolicitudesRepository {
    Mono<SolicitudDeModificacion> generarSolicitud(SolicitudDeModificacion solicitudHecho);
    Mono<SolicitudDeModificacion> buscarSolicitudPorId(Long idSolicitud);
    Flux<SolicitudDeModificacion> obtenerSolicitudes();
    Flux<SolicitudDeModificacion> obtenerSolicitudesPorContribuyente(Long idContribuyente);
    Boolean esValidaLaSolicitud(Long idSolicitud);
    Flux<SolicitudDeModificacion> findByAdministradorInvolucrado(Long idAdmin);
}
