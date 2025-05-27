package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.solicitud.SolicitudDeEliminacion;
import reactor.core.publisher.Mono;

public interface ISolicitudRepository {
    Mono<SolicitudDeEliminacion> save(SolicitudDeEliminacion solicitud);
    Mono<SolicitudDeEliminacion> findById(Long id);
}
