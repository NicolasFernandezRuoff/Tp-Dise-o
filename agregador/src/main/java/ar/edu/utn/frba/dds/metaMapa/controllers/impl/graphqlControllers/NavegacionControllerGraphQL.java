package ar.edu.utn.frba.dds.metaMapa.controllers.impl.graphqlControllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.NavegacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class NavegacionControllerGraphQL {

    private final NavegacionService navegacionService;

    @QueryMapping
    Mono<List<HechoOutputDTO>> findHechosConsensuados(@Argument Long idColeccion, @Argument FiltrosDTO filtro){
        return this.navegacionService.findHechosConsensuados(idColeccion, filtro);
    }

    @QueryMapping
    Mono<List<HechoOutputDTO>> findHechosIrrestrictos(@Argument Long idColeccion, @Argument FiltrosDTO filtro){
        return this.navegacionService.findHechosIrrestrictos(idColeccion, filtro);
    }

    @QueryMapping
    Mono<HechoOutputDTO> findHechoById(@Argument Long idHecho){
        return this.navegacionService.findHechoById(idHecho);
    }
}