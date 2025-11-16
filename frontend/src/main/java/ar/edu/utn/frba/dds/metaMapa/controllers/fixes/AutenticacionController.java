package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping()
@RequiredArgsConstructor
public class AutenticacionController implements IAutenticationController {
    private final IUsuarioService usuarioService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registration() {
        return "registration";
    }

    @GetMapping("/register")
    public String registerGet() {
        return "registration";
    }

    @PostMapping("/register")
    public String register(UserRegisterDTO data, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.registrarUsuario(data);

            AuthResponseDTO authResponse = usuarioService.loginUsuario(data.getEmail(), data.getPassword());

            redirectAttributes.addFlashAttribute("alertaTipo", "success");
            redirectAttributes.addFlashAttribute("alertaMensaje", "¡Registro exitoso! Por favor, inicia sesión.");
            return "redirect:/login";

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", e.getMessage());
            return "redirect:/register";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", e.getMessage());
            return "redirect:/register";
        }
    }
}
