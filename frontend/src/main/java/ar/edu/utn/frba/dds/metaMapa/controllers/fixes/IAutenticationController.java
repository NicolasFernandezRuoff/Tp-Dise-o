package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

public interface IAutenticationController {
    String login();
    String registration();
    String register(
            UserRegisterDTO data, // Spring mapea los campos del form
            RedirectAttributes redirectAttributes
    );
}
