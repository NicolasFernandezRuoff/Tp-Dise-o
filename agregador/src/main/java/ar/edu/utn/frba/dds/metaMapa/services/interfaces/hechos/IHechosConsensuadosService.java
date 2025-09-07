package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechosConsensuadosService {

    /**
     * Obtiene los hechos consensuados de una colección según el modo de navegación y criterios.
     *
     * @param idColeccion ID de la colección.
     * @param criteriosString Lista de criterios en formato String.
     * @return Mono<List<HechoDTO>> con los hechos que cumplen los criterios.
     */
    Mono<List<HechoOutputDTO>> findHechosConsensuados(String idColeccion,
                                                      List<String> criteriosString);
}
