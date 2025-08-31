package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import java.util.List;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import reactor.core.publisher.Mono;

public interface INavegacionService {

    /**
     * Desactiva el criterio de curado, permitiendo ver todos los hechos.
     * @return Mono<Void> que se completa cuando se desactiva el criterio.
     */
    Mono<List<HechoDTO>> findHechosConsensuados(String idColeccion, FiltrosDTO filtros);
    Mono<List<HechoDTO>> findHechosIrrestrictos(String idColeccion, FiltrosDTO filtros);

    /**
     * Busca los hechos de una colección aplicando los criterios activos.
     * @param handle El handle alfanumerico de la colección de la cual buscar los hechos.
     * @return Mono con la lista de hechos filtrados según los criterios activos.
     */
    Mono<List<HechoDTO>> buscarHechos(String handle);
}
