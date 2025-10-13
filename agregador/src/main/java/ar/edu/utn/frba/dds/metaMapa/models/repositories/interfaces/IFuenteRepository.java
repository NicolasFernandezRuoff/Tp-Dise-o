package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;

public interface IFuenteRepository {
    Mono<Fuente> save(Fuente fuente);
    Mono<List<Fuente>> findAll();
    Mono<Fuente> findById(Long id);
    Mono<Fuente> findByTipoOrigenAndIdFuenteExterna(OrigenHecho tipo, Long id);
    Flux<Fuente> findAllByIdFuenteExternaIn(Collection<Long> ids, OrigenHecho tipoOrigen);
}
