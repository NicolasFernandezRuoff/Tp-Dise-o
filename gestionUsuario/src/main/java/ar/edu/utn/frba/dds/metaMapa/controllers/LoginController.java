package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IUsuariosService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
public class LoginController {
    private final IUsuariosService usuariosService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/register")
    public Mono<String> registrarUsuario(
            @RequestParam String nombre,
            @RequestParam String apellido,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false, defaultValue = "false") boolean administrador,
            jakarta.servlet.http.HttpServletRequest request
    ) {
        ContribuyenteDTO nuevoUsuario = new ContribuyenteDTO();
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setApellido(apellido);
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setContraseña(password);

        System.out.println("nuevoUsuario" + nuevoUsuario);

        return this.usuariosService.crearUsuario(nuevoUsuario, administrador)
                .flatMap(usuarioCreado -> {
                    try {
                        request.login(usuarioCreado.getEmail(), password); // Liena para hgacer el login automatico
                        return Mono.just("redirect:/"); // te redirije a la homepegae
                    } catch (Exception e) {
                        return Mono.error(new RuntimeException("Error al iniciar sesión automáticamente", e));
                    }
                });
    }
}
