package ar.edu.utn.frba.dds.metaMapa.controllers.impl.graphqlControllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.impl.NavegacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class NavegacionControllerGraphQL {
    private final NavegacionService navegacionService;
    private final IHechoService hechoService;

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hechosConsensuados")
    Flux<HechoOutputDTO> findHechosConsensuados(@Argument Long idColeccion, @Argument FiltrosDTO filtro){
        return this.navegacionService.findHechosConsensuados(idColeccion, filtro)
                .flatMapMany(Flux::fromIterable);
    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hechosIrrestrictos")
    Flux<HechoOutputDTO> findHechosIrrestrictos(@Argument Long idColeccion, @Argument FiltrosDTO filtro){
        return this.navegacionService.findHechosIrrestrictos(idColeccion, filtro)
                .flatMapMany(Flux::fromIterable);
    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hecho")
    Mono<HechoOutputDTO> findHechoById(@Argument Long idHecho){
        return this.navegacionService.findHechoById(idHecho);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @QueryMapping(name="hechosDe")
    Flux<HechoOutputDTO> findHechosFrom(@Argument Long idUsuario) {
        return this.hechoService.findAllByContribuyenteId(idUsuario);
    }
}