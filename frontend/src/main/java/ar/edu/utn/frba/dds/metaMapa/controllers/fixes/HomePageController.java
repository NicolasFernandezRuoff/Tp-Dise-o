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
        
        System.out.println("=== [HOMEPAGE] Iniciando carga de página de inicio ===");
        System.out.println("Authentication: " + (authentication != null ? "presente" : "null"));
        
        if (authentication != null) {
            System.out.println("  - Principal: " + authentication.getPrincipal().getClass().getName());
            System.out.println("  - Name: " + authentication.getName());
            System.out.println("  - Authorities: " + authentication.getAuthorities());
            model.addAttribute("usuario", authentication.getPrincipal());
        } else {
            System.out.println("  - Usuario no autenticado");
        }
        
        List<ColeccionDTO> colecciones;
        try {
            System.out.println("  - Intentando obtener colecciones...");
            colecciones = coleccionService.buscarTodasSoloColecciones();
            System.out.println("  - Colecciones obtenidas exitosamente: " + colecciones.size());
        } catch (Exception e) {
            System.err.println("  - Error al obtener colecciones en HomePageController: " + e.getMessage());
            System.err.println("  - Tipo de excepción: " + e.getClass().getName());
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

        System.out.println("=== [HOMEPAGE] Página cargada exitosamente ===");
        return "homePage";
    }
}