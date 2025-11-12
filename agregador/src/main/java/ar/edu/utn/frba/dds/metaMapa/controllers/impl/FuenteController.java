package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IFuenteController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/agregacion/fuentes")
public class FuenteController implements IFuenteController {
    private final IFuenteService fuenteService;

    public FuenteController(IFuenteService fuenteService) {
        this.fuenteService = fuenteService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/healthCheck")
    public String healthCheck() {
        return "OK!";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Override
    public Mono<FuenteOutputDTO> save(@RequestBody FuenteInputDTO f) {
        return this.fuenteService.saveFuente(f);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Override
    public Mono<Void> delete(@PathVariable Long id) {
        return null;
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/{id}")
    @Override
    public Mono<List<HechoInputDTO>> findHechosByFuente(@PathVariable Long id) {
        return this.fuenteService.findHechosByFuente(id);
    }

    @PreAuthorize("permitAll()")
    @GetMapping
    public Mono<List<FuenteOutputDTO>> findAllFuentes(){
        return this.fuenteService.findAllFuentes();
    }

}