package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserLoginDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AutenticacionController implements IAutenticationController {
    private final IUsuarioService usuarioService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registration")
    public String register() {
        return "registration";
    }

}
