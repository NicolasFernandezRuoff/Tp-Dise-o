package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/agregacion/usuarios")
@RequiredArgsConstructor
public class UsuariosController {

    private final IHechoService hechoService;
    private final ISolicitudService solicitudService;

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @GetMapping("/{idUsuario}/hechos")
    public Mono<Page<HechoOutputDTO>> getHechosPorUsuario(@PathVariable Long idUsuario,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "4") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return this.hechoService.findAllByContribuyenteId(idUsuario, pageable);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @GetMapping("/{idUsuario}/solicitudes")
    public Flux<SolicitudDeEliminacionOutputDTO> getSolicitudesPorUsuario(@PathVariable Long idUsuario,
                                                                          Authentication authentication) {
        JwtAuthenticationToken token = (JwtAuthenticationToken) authentication;
        String rol = (String) token.getTokenAttributes().get("rol");
        System.out.println("ROL: " + rol);
        return this.solicitudService.findAllSolicitudesBy(idUsuario);
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/solicitudes-pendientes")
    public Flux<SolicitudDeEliminacionOutputDTO> getSolicitudesPendientes() {
        return this.solicitudService.findAllSolicitudesPendientes();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/{idAdmin}/solicitudes-gestionadas")
    public Flux<SolicitudDeEliminacionOutputDTO> getSolicitudesGestionadasPor(@PathVariable Long idAdmin) {
        return this.solicitudService.findAllGestionadasPor(idAdmin);
    }

}