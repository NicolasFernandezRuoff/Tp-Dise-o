package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.AlgoritmoConsensoOutputDTO;
import reactor.core.publisher.Flux;

public interface IAlgoritmoConsensoController {
    /**
     * Obtiene todos los algoritmos de consenso.
     *
     * @return Flux<AlgoritmoConsensoOutputDTO> con la lista de los algoritmos de consenso.
     */
    Flux<AlgoritmoConsensoOutputDTO> findAll();
}
