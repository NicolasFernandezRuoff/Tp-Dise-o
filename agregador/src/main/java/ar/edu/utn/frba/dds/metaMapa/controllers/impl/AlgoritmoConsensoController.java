package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IAlgoritmoConsensoController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("api/agregacion/algoritmos-consenso")
public class AlgoritmoConsensoController implements IAlgoritmoConsensoController {

    // No estoy seguro si debería tener autenticación o no
    @PreAuthorize("permitAll()")
    @Override
    @GetMapping
    public Flux<Map<String, String>> findAll() {
        return Flux.fromIterable(Arrays.stream(AlgoritmoConsenso.values()).toList())
                .map(a -> {
                    Map<String, String> dto = new HashMap<>();
                    dto.put("nombre", a.toString());
                    return dto;
                });
    }
}
