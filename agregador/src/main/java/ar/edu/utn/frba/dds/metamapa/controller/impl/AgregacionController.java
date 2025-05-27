package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.controller.IAgregacionController;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;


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

}
