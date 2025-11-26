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
    public Flux<HechoOutputDTO> findHechosConsensuados(@Argument Long idColeccion,
                                                       @Argument FiltrosDTO filtro, // Spring mapea FiltrosInput -> FiltrosDTO
                                                       @Argument Integer page,
                                                       @Argument Integer size){
        int p = (page != null) ? page : 0;
        int s = (size != null) ? size : 9;
        return this.navegacionService.findHechosConsensuados(idColeccion, filtro, p, s);
    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hechosIrrestrictos")
    public Flux<HechoOutputDTO> findHechosIrrestrictos(@Argument Long idColeccion,
                                                       @Argument FiltrosDTO filtro,
                                                       @Argument Integer page,
                                                       @Argument Integer size) {
        int p = (page != null) ? page : 0;
        int s = (size != null) ? size : 9;
        return this.navegacionService.findHechosIrrestrictos(idColeccion, filtro, p, s);
    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name="hecho")
    public Mono<HechoOutputDTO> findHechoById(@Argument Long idHecho){
        return this.navegacionService.findHechoById(idHecho);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @QueryMapping(name="hechosDe")
    public Mono<Page<HechoOutputDTO>> findHechosFrom( // Retorna Page, no Flux
                                                      @Argument Long idUsuario,
                                                      @Argument Integer page,
                                                      @Argument Integer size
    ) {
        int p = (page != null) ? page : 0;
        int s = (size != null) ? size : 4;
        Pageable pageable = PageRequest.of(p, s);

        return this.hechoService.findAllByContribuyenteId(idUsuario, pageable);
    }
}