package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import reactor.core.publisher.Mono;

public interface IFuenteRepository {
    Mono<Fuente> save(Fuente fuente);
    Mono<Fuente> findById(Long idFuente);
}
