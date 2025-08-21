package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.IHechoController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.HechoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IHechoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping
public class HechoController implements IHechoController {

    private final IHechoService hechoService;

    public HechoController(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    @PostMapping("/hechos")
    public Mono<HechoDTO> saveHecho(@Valid @RequestBody HechoDTO hechoDTO) {
        System.out.println("Se guardó el hecho:" + hechoDTO);
        return hechoService.saveHecho(hechoDTO);
    }

    @GetMapping("/hechos")
    public Mono<List<HechoDTO>> findAll() {
        return hechoService.findAll();
    }

}
