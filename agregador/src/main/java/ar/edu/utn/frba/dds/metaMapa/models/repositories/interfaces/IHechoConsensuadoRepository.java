package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoConsensuadoRepository {

    Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado);
    Flux<Long> findAllIdsByColeccion_Id(Long idColeccion);

    /**
     * Elimina todos los hechos consensuados de una colección específica
     */
    Mono<Void> deleteAllByColeccion_Id(Long idColeccion);

    /**
     * Guarda múltiples hechos consensuados de una vez (operación batch)
     */
    Mono<List<HechoConsensuado>> saveAll(List<HechoConsensuado> hechosConsensuados);

}
