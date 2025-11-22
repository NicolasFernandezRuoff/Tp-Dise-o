package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ISolicitudController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ICambioDeEstadoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import ar.edu.utn.frba.dds.metaMapa.services.port.impl.WebClientAuthSSOAdapter;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion")
public class SolicitudController implements ISolicitudController {
    private final String PATH_SOLICITUDES = "/solicitudes";
    private final ISolicitudService solicitudService;
    private final ICambioDeEstadoService cambioEstadoService;
    private final WebClientAuthSSOAdapter authSSOAdapter;

    public SolicitudController(ISolicitudService solicitudService, 
                               ICambioDeEstadoService cambioEstadoService,
                               WebClientAuthSSOAdapter authSSOAdapter) {
        this.solicitudService = solicitudService;
        this.cambioEstadoService = cambioEstadoService;
        this.authSSOAdapter = authSSOAdapter;
    }

    // No necesita autenticación
    @Override
    @PostMapping(PATH_SOLICITUDES)
    public Mono<SolicitudDeEliminacionOutputDTO> create(@Valid @RequestBody SolicitudDeEliminacionInputDTO solicitud) {
        return solicitudService.create(solicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/aceptacion")
    public Mono<SolicitudDeEliminacionOutputDTO> accept(@PathVariable Long id, @RequestParam(required = false) Long idAdmin, Authentication authentication) {
        System.out.println("=== [SOLICITUD CONTROLLER - AGREGADOR] Aceptar Solicitud ===");
        System.out.println("ID Solicitud: " + id);
        
        // Si viene idAdmin como parámetro, usarlo directamente
        if (idAdmin != null) {
            System.out.println("ID Admin recibido como parámetro: " + idAdmin);
            return cambioEstadoService.accept(id, idAdmin);
        }
        
        // Si no, obtener el email del JWT y consultar auth-sso
        return obtenerIdAdminDesdeJWT(authentication)
                .flatMap(adminId -> {
                    System.out.println("ID Admin obtenido desde auth-sso: " + adminId);
                    return cambioEstadoService.accept(id, adminId);
                });
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/cancelacion")
    public Mono<SolicitudDeEliminacionOutputDTO> decline(@PathVariable Long id, @RequestParam(required = false) Long idAdmin, Authentication authentication){
        System.out.println("=== [SOLICITUD CONTROLLER - AGREGADOR] Rechazar Solicitud ===");
        System.out.println("ID Solicitud: " + id);
        
        // Si viene idAdmin como parámetro, usarlo directamente
        if (idAdmin != null) {
            System.out.println("ID Admin recibido como parámetro: " + idAdmin);
            return cambioEstadoService.decline(id, idAdmin);
        }
        
        // Si no, obtener el email del JWT y consultar auth-sso
        return obtenerIdAdminDesdeJWT(authentication)
                .flatMap(adminId -> {
                    System.out.println("ID Admin obtenido desde auth-sso: " + adminId);
                    return cambioEstadoService.decline(id, adminId);
                });
    }

    /** TODO
     * Obtiene el ID del administrador desde auth-sso usando el email del JWT
     */
    private Mono<Long> obtenerIdAdminDesdeJWT(Authentication authentication) {
        try {
            // Extraer el email del JWT
            String email = null;
            
            if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
                Jwt jwt = (Jwt) authentication.getPrincipal();
                email = jwt.getSubject(); // El subject del JWT contiene el email
                System.out.println("Email extraído del JWT: " + email);
            } else if (authentication != null) {
                email = authentication.getName();
                System.out.println("Email extraído de authentication.getName(): " + email);
            }
            
            if (email == null) {
                System.err.println("⚠️ No se pudo extraer el email del JWT");
                return Mono.error(new RuntimeException("No se pudo obtener el email del usuario autenticado"));
            }
            
            // Consultar auth-sso para obtener el ID del usuario
            return authSSOAdapter.obtenerUsuarioPorEmail(email)
                    .map(usuario -> {
                        System.out.println("Usuario obtenido de auth-sso: ID=" + usuario.getId() + ", Email=" + usuario.getEmail());
                        return usuario.getId();
                    })
                    .switchIfEmpty(Mono.error(new RuntimeException("No se encontró usuario en auth-sso con email: " + email)));
            
        } catch (Exception e) {
            System.err.println("⚠️ Error al obtener ID admin desde JWT: " + e.getMessage());
            return Mono.error(new RuntimeException("Error al obtener ID del administrador: " + e.getMessage()));
        }
    }

    // Permitir acceso sin autenticación para que el frontend pueda consultar
    @Override
    @GetMapping(PATH_SOLICITUDES + "/{id}")
    public Mono<SolicitudDeEliminacionOutputDTO> findById(@PathVariable Long id) {
        return solicitudService.findById(id);
    }

    // Permitir acceso sin autenticación para que el frontend pueda consultar
    @Override
    @GetMapping(PATH_SOLICITUDES)
    public Flux<SolicitudDeEliminacionOutputDTO> findAll() {
        return solicitudService.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @GetMapping(PATH_SOLICITUDES + "/admin/{idAdmin}")
    public Flux<SolicitudDeEliminacionOutputDTO> findByAdmin(@PathVariable Long idAdmin) {
        return solicitudService.findByAdmin(idAdmin);
    }
}