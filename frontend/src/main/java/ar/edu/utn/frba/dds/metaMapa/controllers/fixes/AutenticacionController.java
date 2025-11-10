package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    @PostMapping("/register")
    public String register(UserRegisterDTO data, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.registrarUsuario(data);

            redirectAttributes.addFlashAttribute("alertaTipo", "success");
            redirectAttributes.addFlashAttribute("alertaMensaje", "¡Registro exitoso! Por favor, inicia sesión.");

            return "redirect:/login";
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());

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
