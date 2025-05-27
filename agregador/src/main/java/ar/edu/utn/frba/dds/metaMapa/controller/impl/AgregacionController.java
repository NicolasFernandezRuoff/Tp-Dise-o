package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.controller.IAgregacionController;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;


@RestController
@RequestMapping("api/agregacion")
public class AgregacionController implements IAgregacionController {
    private final IAgregacionService agregacionService;

    public AgregacionController(IAgregacionService agregacionService) {
        this.agregacionService = agregacionService;
    }

    @PostMapping("/hechos")
    public Mono<HechoDTO> save(@Valid @RequestBody HechoDTO hechoDTO) {
        return agregacionService.create(hechoDTO);
    }

    @GetMapping("/colecciones/{id}")
    public Mono<List<HechoDTO>> findById(@PathVariable Long id) {
        return agregacionService.findById(id);
    }

    @GetMapping("/hechos")
    public Mono<List<HechoDTO>> findAll() {
        return agregacionService.findAll();
    }
    // ODA COMO ANDAMO?? -> ︻╦╤─ ҉ Te disparo piu piu

}