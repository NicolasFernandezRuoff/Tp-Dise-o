package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import reactor.core.publisher.Flux;
import java.util.Map;

public interface IAlgoritmoConsensoController {
    /**
     * Obtiene todos los algoritmos de consenso.
     *
     * @return Flux<Map<String, String>> con la lista de los algoritmos de consenso donde "nombre" es el algoritmo.
     */
    Flux<Map<String, String>> findAll();
}
