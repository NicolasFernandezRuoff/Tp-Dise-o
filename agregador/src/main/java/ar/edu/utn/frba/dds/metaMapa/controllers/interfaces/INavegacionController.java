package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import org.springframework.web.bind.annotation.PathVariable;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface INavegacionController {

    /**
     * Obtiene los hechos irrestrictos de una colección según los filtros proporcionados.
     *
     * @param coleccionId ID de la colección.
     * @param filtrosDTO Objeto FiltrosDTO con los criterios de filtrado.
     * @return Mono<List<HechoDTO>> con la lista de hechos que cumplen los criterios.
     */
    Mono<List<HechoOutputDTO>> findHechosIrrestrictos(@PathVariable Long coleccionId,
                                                     FiltrosDTO filtrosDTO);

    /**
     * Obtiene los hechos consensuados de una colección según los filtros proporcionados.
     *
     * @param coleccionId ID de la colección.
     * @param filtrosDTO Objeto FiltrosDTO con los criterios de filtrado.
     * @return Mono<List<HechoDTO>> con la lista de hechos que cumplen los criterios.
     */
    Mono<List<HechoOutputDTO>> findHechosConsensuados(@PathVariable Long coleccionId,
                                          FiltrosDTO filtrosDTO);

    Mono<HechoOutputDTO> findHechoById(@PathVariable Long idHecho);
}

