package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IFuenteRepository {
    Mono<Fuente> save(Fuente fuente);
    Mono<List<Fuente>> findAll();
    Mono<Fuente> findById(Long id);
    Mono<Fuente> findByTipoOrigenAndIdFuenteExterna(Long id, OrigenHecho tipo);
}
