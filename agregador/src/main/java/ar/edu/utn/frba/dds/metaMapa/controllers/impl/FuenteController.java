package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.IFuenteController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RequestMapping("api/agregacion/fuentes")
@RestController
public class FuenteController implements IFuenteController {

    @PostMapping
    @Override
    public Mono<FuenteDTO> save(@RequestBody FuenteDTO f) {
        return null;
    }

    @DeleteMapping("/{id}")
    @Override
    public Mono<Void> delete(@PathVariable Long id) {
        return null;
    }

    @GetMapping("/{id}")
    @Override
    public Mono<FuenteDTO> findByFuenteHashCode(@PathVariable Long id) {
        return null;
    }
}
