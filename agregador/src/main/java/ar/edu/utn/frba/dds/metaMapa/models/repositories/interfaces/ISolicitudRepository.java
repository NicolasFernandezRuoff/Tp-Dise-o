package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ISolicitudRepository {
    Mono<SolicitudDeEliminacion> save(SolicitudDeEliminacion solicitud);
    Mono<SolicitudDeEliminacion> findById(Long id);
    Mono<List<SolicitudDeEliminacion>> findAll();
    Mono<SolicitudDeEliminacion> findByHecho_Id(Long id);
}
