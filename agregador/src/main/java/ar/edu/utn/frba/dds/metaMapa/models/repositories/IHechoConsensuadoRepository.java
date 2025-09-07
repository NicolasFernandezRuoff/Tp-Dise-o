package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

public interface IHechoConsensuadoRepository {

    Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado);
    Mono<List<HechoConsensuado>> findAllByColeccion_Id(Long idColeccion);
}
