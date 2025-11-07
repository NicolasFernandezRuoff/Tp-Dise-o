package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IUsuariosService;
import jakarta.servlet.http.HttpServletRequest;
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
    public String registrarUsuario(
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

        try {
            this.usuariosService.crearUsuario(nuevoUsuario, administrador).block();

            request.login(email, password);

            return "redirect:/";
        } catch (Exception e) {
            return "redirect:/login?error=true";
        }
    }
}