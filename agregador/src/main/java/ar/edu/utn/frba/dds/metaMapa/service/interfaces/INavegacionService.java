package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import java.util.List;

import ar.edu.utn.frba.dds.metaMapa.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Mono;

public interface INavegacionService {

    /**
     * Activa el criterio de curado para filtrar hechos consensuados.
     * @return Mono<Void> que se completa cuando se activa el criterio.
     */
    Mono<Void> activarCurado();

    /**
     * Desactiva el criterio de curado, permitiendo ver todos los hechos.
     * @return Mono<Void> que se completa cuando se desactiva el criterio.
     */
    Mono<Void> desactivarCurado();

    /**
     * Busca los hechos de una colección aplicando los criterios activos.
     * @param handle El handle alfanumerico de la colección de la cual buscar los hechos.
     * @return Mono con la lista de hechos filtrados según los criterios activos.
     */
    Mono<List<HechoDTO>> buscarHechos(String handle);
}
