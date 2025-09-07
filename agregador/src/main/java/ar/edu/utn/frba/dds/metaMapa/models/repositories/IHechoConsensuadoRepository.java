package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

public interface IHechoConsensuadoRepository {

    Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado);

    Mono<List<HechoConsensuado>> findByColeccion(String coleccion);

    Mono<Set<Long>> findIdsByColeccion(String handle);

    /**
     * Elimina todos los hechos consensuados de una colección específica
     */
    Mono<Void> deleteByColeccion(String idColeccion);

    /**
     * Guarda múltiples hechos consensuados de una vez (operación batch)
     */
    Mono<Void> saveAll(List<HechoConsensuado> hechosConsensuados);

    Mono<List<HechoConsensuado>> findByColeccion(Long coleccion);

}
