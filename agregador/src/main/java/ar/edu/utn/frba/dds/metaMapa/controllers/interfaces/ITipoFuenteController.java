package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import reactor.core.publisher.Flux;

public interface ITipoFuenteController {
    /**
     * Obtiene todos los orígenes de hecho.
     *
     * @return Flux<OrigenHecho> con la lista de los orígenes.
     */
    Flux<OrigenHecho> findAll();
}
