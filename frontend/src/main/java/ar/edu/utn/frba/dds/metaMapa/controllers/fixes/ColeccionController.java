package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Controller
@RequestMapping("/colecciones")
public class ColeccionController implements IColeccionController {
    private final IColeccionService coleccionService;

    public ColeccionController(IColeccionService coleccionService) {
        this.coleccionService = coleccionService;
    }
    
    @GetMapping("/{id}")
    public Mono<ColeccionDTO> findById(@PathVariable Long id, FiltroColeccionDTO filtros) {
        return this.coleccionService.findById(id, filtros)
                .flatMap(v -> {

                });
    }

    @PostMapping("/crear")
    public Mono<ColeccionAgregacion> create(ColeccionDTO nuevaColeccion) {
        return null;
    }
}
