package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IHechoController {

    /**
     * Guarda un nuevo hecho en la base de datos.
     *
     * @param hechoDTO Objeto HechoDTO con los datos del hecho a guardar. Debe ser válido (@Valid).
     * @return Mono<HechoDTO> con el hecho guardado.
     */
    Mono<HechoOutputDTO> saveHecho(@Valid @RequestBody HechoInputDTO hechoDTO);

    /**
     * Obtiene todos los hechos existentes.
     *
     * @return Mono<List<HechoDTO>> con la lista de todos los hechos.
     */
    Flux<HechoOutputDTO> findAll();
}
