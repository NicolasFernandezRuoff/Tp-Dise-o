package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/colecciones")
public class ColeccionController implements IColeccionController {
    private final IColeccionService coleccionService;

    public ColeccionController(IColeccionService coleccionService) {
        this.coleccionService = coleccionService;
    }
    
    @GetMapping("/{id}")
    public Mono<String> verUnaColeccion(@PathVariable Long id,
                                        FiltroColeccionDTO filtros,
                                        Model model) {
        return this.coleccionService.findById(id, filtros)
                .flatMap(v -> {
                    model.addAttribute("coleccion", v.getColeccion());
                    model.addAttribute("filtro", v.getFiltrosAplicados());
                    model.addAttribute("filtros", v.getFiltrosAplicados());
                });
    }

    @PostMapping("/crear")
    public Mono<String> crear(ColeccionDTO nuevaColeccion) {
        return null;
    }

    @PostMapping("/form-coleccion-nueva")
    public Mono<String> formCreacion() {
        return null;
    }
}
