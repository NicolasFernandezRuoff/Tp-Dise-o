package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IHechoController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion/hechos")
public class
HechoController implements IHechoController {

    private final IHechoService hechoService;

    public HechoController(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    // No necesita autenticación
    @PreAuthorize("permitAll()")
    @PostMapping
    public Mono<HechoOutputDTO> saveHecho(@Valid @RequestBody HechoInputDTO hechoDTO) {
        System.out.println("=== [CONTROLLER] Recibiendo hecho ===");
        System.out.println("Hecho recibido: " + hechoDTO);
        return hechoService.saveHecho(hechoDTO)
                .doOnSuccess(result -> System.out.println("✅ [CONTROLLER] Hecho guardado exitosamente"))
                .doOnError(error -> {
                    System.err.println("❌ [CONTROLLER] Error al guardar hecho: " + error.getMessage());
                    error.printStackTrace();
                });
    }

    // No necesita autenticación
    @PreAuthorize("permitAll()")
    @GetMapping
    public Mono<List<HechoOutputDTO>> findAll() {
        return hechoService.findAll();
    }

    // Requiere autenticación para obtener los hechos del usuario logueado
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mis-hechos")
    public Mono<List<HechoOutputDTO>> findMisHechos(Authentication authentication) {
        System.out.println("========================================");
        System.out.println("=== [AGREGADOR CONTROLLER] Endpoint /api/agregacion/hechos/mis-hechos ===");
        System.out.println("========================================");
        
        // Validar que hay autenticación
        if (authentication == null) {
            System.err.println("  - ERROR: authentication es NULL");
            System.err.println("  - Esto NO debería pasar con @PreAuthorize(\"isAuthenticated()\")");
            System.err.println("========================================");
            return Mono.just(List.of());
        }
        
        System.out.println("  - Authentication presente: " + authentication.getClass().getName());
        System.out.println("  - isAuthenticated: " + authentication.isAuthenticated());
        System.out.println("  - Principal type: " + authentication.getPrincipal().getClass().getName());
        
        // Validar que el principal es un JWT
        if (!(authentication.getPrincipal() instanceof Jwt)) {
            System.err.println("  - ERROR: Principal NO es un JWT");
            System.err.println("  - Tipo actual: " + authentication.getPrincipal().getClass().getName());
            System.err.println("========================================");
            return Mono.just(List.of());
        }
        
        Jwt jwt = (Jwt) authentication.getPrincipal();
        System.out.println("  - JWT obtenido correctamente");
        System.out.println("  - Claims disponibles: " + jwt.getClaims().keySet());
        
        // Obtener el email del JWT
        String email = jwt.getClaimAsString("email");
        System.out.println("  - Email extraído del JWT: '" + email + "'");
        
        if (email == null || email.trim().isEmpty()) {
            System.err.println("========================================");
            System.err.println("  - ERROR CRÍTICO: Email NO encontrado en JWT");
            System.err.println("  - Claims disponibles: " + jwt.getClaims());
            System.err.println("  - POSIBLE CAUSA: El JWT no contiene el claim 'email'");
            System.err.println("  - VERIFICAR: JwtUtil.generarAccessToken() en auth-sso");
            System.err.println("========================================");
            return Mono.just(List.of());
        }
        
        System.out.println("  - Llamando a hechoService.findByContribuyenteEmail()...");
        
        // Buscar hechos del contribuyente
        return hechoService.findByContribuyenteEmail(email)
                .doOnSuccess(hechos -> {
                    System.out.println("========================================");
                    System.out.println("  - ÉXITO: Retornando " + hechos.size() + " hechos");
                    System.out.println("========================================");
                })
                .doOnError(error -> {
                    System.err.println("========================================");
                    System.err.println("  - ERROR en hechoService.findByContribuyenteEmail()");
                    System.err.println("  - Mensaje: " + error.getMessage());
                    System.err.println("  - Tipo: " + error.getClass().getName());
                    System.err.println("========================================");
                    error.printStackTrace();
                });
    }

}
