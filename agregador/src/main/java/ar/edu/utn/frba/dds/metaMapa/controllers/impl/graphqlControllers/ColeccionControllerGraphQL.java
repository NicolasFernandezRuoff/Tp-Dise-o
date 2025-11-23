package ar.edu.utn.frba.dds.metaMapa.controllers.impl.graphqlControllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
public class ColeccionControllerGraphQL {
    private final IColeccionService coleccionService;

    @PreAuthorize("permitAll()")
    @QueryMapping(name = "coleccion")
    Mono<ColeccionOutputDTO> findColeccionById(@Argument Long id) {
        return this.coleccionService.getColeccion(id);
    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name = "colecciones")
    Flux<ColeccionOutputDTO> findAllColecciones() {
        return this.coleccionService.getAllColecciones();
    }

}
