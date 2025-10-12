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
                             Model model, Authentication authentication) {

        if (authentication != null) {
            model.addAttribute("usuario", authentication.getPrincipal());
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
