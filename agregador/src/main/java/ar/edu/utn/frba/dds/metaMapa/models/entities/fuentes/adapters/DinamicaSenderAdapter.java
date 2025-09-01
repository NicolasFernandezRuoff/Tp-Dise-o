package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import reactor.core.publisher.Mono;

public interface DinamicaSenderAdapter {
    Mono<Void> sendDeletedHecho(Long idHecho);
}
