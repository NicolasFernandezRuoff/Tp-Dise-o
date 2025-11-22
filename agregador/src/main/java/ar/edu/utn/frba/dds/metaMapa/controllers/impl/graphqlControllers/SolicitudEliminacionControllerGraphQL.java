package ar.edu.utn.frba.dds.metaMapa.controllers.impl.graphqlControllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
public class SolicitudEliminacionControllerGraphQL {
    private final ISolicitudService solicitudService;

    @QueryMapping
    public Flux<SolicitudDeEliminacionOutputDTO> findAllSolicitudes() {
        return this.solicitudService.findAll().flatMapMany(Flux::fromIterable);
    }

    @QueryMapping
    public Mono<SolicitudDeEliminacionOutputDTO> findSolicitudById(@Argument Long id) {
        return this.solicitudService.findById(id);
    }

    @QueryMapping
    public Mono<SolicitudDeEliminacionOutputDTO> findAllSolicitudesFrom(Long idUsuario) {
        return null; // this.solicitudService.findAll
    }
}
