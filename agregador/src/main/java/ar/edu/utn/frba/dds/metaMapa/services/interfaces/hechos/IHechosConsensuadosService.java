package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechosConsensuadosService {

    /**
     * Obtiene los hechos consensuados de una colección según el modo de navegación y criterios.
     *
     * @param idColeccion ID de la colección.
     * @param modo Modo de navegación a aplicar.
     * @param criteriosString Lista de criterios en formato String.
     * @return Mono<List<HechoDTO>> con los hechos que cumplen los criterios.
     */
    Mono<List<HechoDTO>> findHechosConsensuados(String idColeccion,
                                                ModoNavegacion modo,
                                                List<String> criteriosString);
}
