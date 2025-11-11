package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IHechoController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion/hechos")
public class
HechoController implements IHechoController {

    private final IHechoService hechoService;

    public HechoController(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    // No necesita autenticación
    @PreAuthorize("permitAll()")
    @PostMapping
    public Mono<HechoOutputDTO> saveHecho(@Valid @RequestBody HechoInputDTO hechoDTO) {
        System.out.println("Se guardó el hecho:" + hechoDTO);
        return hechoService.saveHecho(hechoDTO);
    }

    // No necesita autenticación
    @PreAuthorize("permitAll()")
    @GetMapping
    public Mono<List<HechoOutputDTO>> findAll() {
        return hechoService.findAll();
    }

}
