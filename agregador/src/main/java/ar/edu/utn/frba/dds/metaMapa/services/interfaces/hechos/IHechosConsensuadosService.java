package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechosConsensuadosService {

    /**
     * Obtiene los hechos consensuados de una colección según el modo de navegación y criterios.
     *
     * @param idColeccion ID de la colección.
     * @param criteriosString Lista de criterios en formato String.
     * @return Flux<HechoDTO> con los hechos que cumplen los criterios.
     */
    Flux<HechoOutputDTO> findHechosConsensuados(String idColeccion,
                                                 List<String> criteriosString);
}
