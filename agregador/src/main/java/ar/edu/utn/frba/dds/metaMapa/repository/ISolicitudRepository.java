package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud.SolicitudDeEliminacion;
import reactor.core.publisher.Mono;

public interface ISolicitudRepository {
    Mono<SolicitudDeEliminacion> save(SolicitudDeEliminacion solicitud);
    Mono<SolicitudDeEliminacion> findById(Long id);
}
