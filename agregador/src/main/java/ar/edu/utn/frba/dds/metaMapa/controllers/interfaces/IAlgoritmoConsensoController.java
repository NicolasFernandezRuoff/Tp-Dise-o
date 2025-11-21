package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import reactor.core.publisher.Flux;
import java.util.Map;

public interface IAlgoritmoConsensoController {
    /**
     * Obtiene todos los algoritmos de consenso.
     *
     * @return Flux<AlgoritmoConsensoOutputDTO> con la lista de los algoritmos de consenso.
     */
    Flux<Map<String, String>> findAll();
}
