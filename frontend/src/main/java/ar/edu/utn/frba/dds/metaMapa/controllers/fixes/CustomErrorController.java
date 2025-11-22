package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());

            if (statusCode == HttpStatus.FORBIDDEN.value()) {
                model.addAttribute("mensaje", "No tenés permiso para acceder a esta página.");
                return "error/403";
            } else if (statusCode == HttpStatus.NOT_FOUND.value()) {
                model.addAttribute("mensaje", "La página que buscás no existe.");
                return "error/404";
            } else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                model.addAttribute("mensaje", "Ocurrió un error inesperado en el servidor.");
                return "error/500";
            }
        }

        model.addAttribute("mensaje", "Error desconocido.");
        return "error/error";
    }

    @RequestMapping("/error/500")
    public String error500(Model model) {
        model.addAttribute("mensaje", "Ocurrió un error inesperado en el servidor.");
        return "error/500";
    }

    @RequestMapping("/error/404")
    public String error404(Model model) {
        model.addAttribute("mensaje", "La página que buscás no existe.");
        return "error/404";
    }

    @RequestMapping("/error/403")
    public String error403(Model model) {
        model.addAttribute("mensaje", "No tenés permiso para acceder a esta página.");
        return "error/403";
    }
}

