package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ITipoFuenteController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import org.springframework.security.access.prepost.PreAuthorize;
import io.sentry.Sentry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("api/agregador/tipo-fuentes")
public class TipoFuenteController implements ITipoFuenteController {

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping
    public Flux<String> findAll() {
        return Flux.fromIterable(Arrays.stream(OrigenHecho.values())
                .map(o -> {
                    String tipoFuente = o.toString().toLowerCase();
                    return tipoFuente.substring(0, 1).toUpperCase() + tipoFuente.substring(1);
                }).toList());
    }
}