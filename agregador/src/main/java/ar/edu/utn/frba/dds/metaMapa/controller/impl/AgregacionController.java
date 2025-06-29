package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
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
    public Mono<HechoDTO> saveHecho(@Valid @RequestBody HechoDTO hechoDTO) {
        return agregacionService.saveHecho(hechoDTO);
    }

    @GetMapping("/colecciones/{id}")
    public Mono<List<HechoDTO>> findById(@PathVariable Long id) {
        return agregacionService.findById(id);
    }

    @GetMapping("/hechos")
    public Mono<List<HechoDTO>> findAll() {
        return agregacionService.findAll();
    }

    @PostMapping("/fuentes")
    public Mono<FuenteDTO> saveFuente(@Valid @RequestBody FuenteDTO fuenteDTO) {
        System.out.println("Entre a /Fuentes" + fuenteDTO.toString() + fuenteDTO.getPath().toString());
        return this.agregacionService.saveFuente(fuenteDTO);
    }

}