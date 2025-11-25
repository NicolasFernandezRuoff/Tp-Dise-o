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

    @PreAuthorize("hasRole('ADMIN')")
    @QueryMapping(name = "solicitudesDe")
    public Flux<SolicitudDeEliminacionOutputDTO> getSolicitudesPorUsuario(
            @Argument Long idUsuario,
            Authentication authentication // Spring Security nos deja con graph tmb
    ) {
        JwtAuthenticationToken token = (JwtAuthenticationToken) authentication;
        String rol = (String) token.getTokenAttributes().get("rol");
        //if(rol.equalsIgnoreCase(Rol.ADMIN.toString())) return this.solicitudService.findByAdmin(idUsuario);
        //else return this.solicitudService.findAllByIdContribuyente(idUsuario);
        return null;
    }
}
