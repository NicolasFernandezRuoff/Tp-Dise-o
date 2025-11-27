package ar.edu.utn.frba.dds.metaMapa.controllers.impl.graphqlControllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
public class SolicitudEliminacionControllerGraphQL {
    private final ISolicitudService solicitudService;

    @PreAuthorize("permitAll()")
    @QueryMapping(name="solicitudes")
    public Flux<SolicitudDeEliminacionOutputDTO> findAllSolicitudes() {
        return this.solicitudService.findAll();
    }

    @PreAuthorize("permitAll()")
    @QueryMapping(name="solicitud")
    public Mono<SolicitudDeEliminacionOutputDTO> findSolicitudById(@Argument Long id) {
        return this.solicitudService.findById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @QueryMapping(name = "solicitudesDe")
    public Flux<SolicitudDeEliminacionOutputDTO> getSolicitudesPorUsuario(
            @Argument Long idUsuario
    ) {
        return this.solicitudService.findAllSolicitudesBy(idUsuario);
    }

    /**
     * Equivalente a: GET /solicitudes-pendientes
     */
    @PreAuthorize("hasRole('ADMIN')")
    @QueryMapping(name = "solicitudesPendientes")
    public Flux<SolicitudDeEliminacionOutputDTO> getSolicitudesPendientes() {
        return this.solicitudService.findAllSolicitudesPendientes();
    }

    /**
     * Equivalente a: GET /{idAdmin}/solicitudes-gestionadas
     */
    @PreAuthorize("hasRole('ADMIN')")
    @QueryMapping(name = "solicitudesGestionadasPor")
    public Flux<SolicitudDeEliminacionOutputDTO> getSolicitudesGestionadasPor(@Argument Long idAdmin) {
        return this.solicitudService.findAllGestionadasPor(idAdmin);
    }
}
