package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;


import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ICategoriaController {
    /**
     * Crea categoria
     * @param categoria
     * @return Mono<CategoriaOutputDTO>
     */
    Mono<CategoriaOutputDTO> create(CategoriaInputDTO categoria);

    /**
     * Crea categoria
     * @param data lista de las categorias a crear
     * @return Flux<CategoriaOutputDTO> lista de las categorias creadas
     */
    Flux<CategoriaOutputDTO> createAll(@RequestBody List<CategoriaInputDTO> data);

    /**
     * Borra categoria segun id
     * @param id
     * @return Mono<Void>
     */
    Mono<Void> delete(Long id);

    /**
     * Trae todas las categorias
     * @return Mono<List<CategoriaOutputDTO>>
     */
    Mono<List<CategoriaOutputDTO>> findAll();
}
