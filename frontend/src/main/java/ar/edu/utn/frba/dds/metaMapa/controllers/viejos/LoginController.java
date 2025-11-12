<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/LoginController.java
package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IUsuariosService;
=======
package ar.edu.utn.frba.dds.metaMapa.controllers.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IUsuariosService;
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/viejos/LoginController.java
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
            // Verificar si es un error de usuario ya existente
            if (e.getCause() != null && e.getCause() instanceof ar.edu.utn.frba.dds.metaMapa.exception.UsuarioYaExisteException) {
                return "redirect:/login?error=userExists";
            } else if (e.getMessage() != null && e.getMessage().toLowerCase().contains("ya existe")) {
                return "redirect:/login?error=userExists";
            }
            return "redirect:/login?error=true";
        }
    }
}

 */