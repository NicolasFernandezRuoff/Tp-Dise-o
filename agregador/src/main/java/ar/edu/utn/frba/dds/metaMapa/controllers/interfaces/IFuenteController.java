package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IFuenteController {

    /**
     * Guarda una nueva fuente en la base de datos.
     *
     * @param f Objeto FuenteDTO con los datos de la fuente a guardar.
     * @return Mono<FuenteDTO> con la fuente guardada.
     */
    Mono<FuenteOutputDTO> save(FuenteInputDTO f);

    /**
     * Elimina una fuente por su ID.
     *
     * @param id ID de la fuente a eliminar.
     * @return Mono<Void> indicando la finalización de la operación.
     */
    Mono<Void> delete(@PathVariable Long id);


    Flux<HechoInputDTO> findHechosByFuente(@PathVariable Long id);

}
