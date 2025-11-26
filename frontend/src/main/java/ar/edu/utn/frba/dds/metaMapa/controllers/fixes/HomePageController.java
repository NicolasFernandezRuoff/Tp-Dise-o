package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
// ¡No más imports de Reactor (Mono/Flux)!
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomePageController {
    private final IColeccionService coleccionService;

    @GetMapping("/")
    public String home(@RequestParam(name = "startIndex", defaultValue = "0") int startIndex,
                       Model model, Authentication authentication) {

        if (authentication != null) {
            model.addAttribute("usuario", authentication.getPrincipal());
        } else {
            System.out.println("  - Usuario no autenticado");
        }
        
        List<ColeccionDTO> colecciones;
        try {
            colecciones = coleccionService.buscarTodasSoloColecciones();
            System.out.println("Colecciones: " + colecciones);
        } catch (Exception e) {
            e.printStackTrace();
            colecciones = java.util.Collections.emptyList();
        }

        int pageSize = 4;
        int total = colecciones.size();
        int fromIndex = Math.max(0, startIndex);
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<ColeccionDTO> pagina = colecciones.isEmpty() ? colecciones : colecciones.subList(fromIndex, toIndex);

        model.addAttribute("colecciones", pagina);
        model.addAttribute("startIndex", fromIndex);
        model.addAttribute("hasPrevious", fromIndex > 0);
        model.addAttribute("hasNext", toIndex < total);

        if (!colecciones.isEmpty()) {
            ColeccionDTO destacada = colecciones.stream()
                    .filter(c -> c.getImagen() != null && !c.getImagen().isEmpty())
                    .findFirst()
                    .orElse(colecciones.get(0));

            model.addAttribute("coleccionDestacada", destacada);
        }

        return "homePage";
    }
}