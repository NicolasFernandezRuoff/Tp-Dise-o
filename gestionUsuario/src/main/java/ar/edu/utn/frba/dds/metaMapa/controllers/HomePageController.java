package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomePageController {
    private final IColeccionesService coleccionesService;

    @GetMapping("/")
    public Mono<String> home(@RequestParam(name = "startIndex", defaultValue = "0") int startIndex,
                             @RequestParam(name = "solicitudEliminacionCreada", required = false) Boolean solicitudEliminacionCreada,
                             @RequestParam(name = "error", required = false) String error,
                             Model model, Authentication authentication) {

        if (authentication != null) {
            model.addAttribute("usuario", authentication.getPrincipal());
        }

        // Agregar mensajes de éxito/error
        if (solicitudEliminacionCreada != null && solicitudEliminacionCreada) {
            model.addAttribute("mensajeExito", "Solicitud de eliminación creada exitosamente");
        }
        if (error != null) {
            if (error.equals("solicitudYaExiste")) {
                model.addAttribute("mensajeError", "Este hecho ya tiene una solicitud de eliminación pendiente");
            } else if (error.equals("solicitudEliminacionFallida")) {
                model.addAttribute("mensajeError", "Error al crear la solicitud de eliminación");
            }
        }

        int pageSize = 4; // !cantidad de colecciones por página!

        return coleccionesService.obtenerColecciones()
                .collectList()
                .doOnNext(colecciones -> {
                    int total = colecciones.size();
                    int fromIndex = Math.max(0, startIndex);
                    int toIndex = Math.min(fromIndex + pageSize, total);

                    List<ColeccionDTO> pagina = colecciones.subList(fromIndex, toIndex);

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
                })
                .then(Mono.just("homePage"));
    }


}
