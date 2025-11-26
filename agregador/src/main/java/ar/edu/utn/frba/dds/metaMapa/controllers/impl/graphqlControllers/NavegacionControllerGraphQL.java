package ar.edu.utn.frba.dds.metaMapa.controllers.impl.graphqlControllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.NavegacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
public class NavegacionControllerGraphQL {
    private final NavegacionService navegacionService;
    private final IHechoService hechoService;

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hechosConsensuados")
    Flux<HechoOutputDTO> findHechosConsensuados(@Argument Long idColeccion, @Argument FiltrosDTO filtro){
        return this.navegacionService.findHechosConsensuados(idColeccion, filtro, 1, 1)
                .flatMapMany(Flux::fromIterable);

    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hechosIrrestrictos")
    Flux<HechoOutputDTO> findHechosIrrestrictos(@Argument Long idColeccion, @Argument FiltrosDTO filtro){
        return this.navegacionService.findHechosIrrestrictos(idColeccion, filtro, 1, 1)
                .flatMapMany(Flux::fromIterable);

    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hecho")
    Mono<HechoOutputDTO> findHechoById(@Argument Long idHecho){
        return this.navegacionService.findHechoById(idHecho);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @QueryMapping(name="hechosDe")
    public Mono<Page<HechoOutputDTO>> findHechosFrom(
            @Argument Long idUsuario,
            @Argument Integer page, // Usar Integer para permitir nulos si el schema no tiene default
            @Argument Integer size
    ) {
        int pageNumber = (page != null) ? page : 0;
        int pageSize = (size != null) ? size : 4;

        Pageable pageable = PageRequest.of(pageNumber, pageSize);

        return this.hechoService.findAllByContribuyenteId(idUsuario, pageable);
    }
}