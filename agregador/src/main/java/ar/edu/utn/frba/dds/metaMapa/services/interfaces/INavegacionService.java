package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import java.util.List;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface INavegacionService {

    /**
     * Obtiene los hechos consensuados de una colección según filtros.
     *
     * @param idColeccion ID de la colección.
     * @param filtros     Objeto FiltrosDTO con los criterios de filtrado.
     * @param page
     * @param size
     * @return Flux<HechoDTO> con los hechos que cumplen los criterios.
     */

    Flux<HechoOutputDTO> findHechosConsensuados(Long idColeccion, FiltrosDTO filtros, int page, int size);


    /**
     * Obtiene los hechos irrestrictos de una colección según filtros.
     *
     * @param idColeccion ID de la colección.
     * @param filtros Objeto FiltrosDTO con los criterios de filtrado.
     * @return Flux<HechoDTO> con los hechos que cumplen los criterios.
     */
    Flux<HechoOutputDTO> findHechosIrrestrictos(Long idColeccion, FiltrosDTO filtros,int page, int size);


    Mono<HechoOutputDTO> findHechoById(Long idHecho);

}