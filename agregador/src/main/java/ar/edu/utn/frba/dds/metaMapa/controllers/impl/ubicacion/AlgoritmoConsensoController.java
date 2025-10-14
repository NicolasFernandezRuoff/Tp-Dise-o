package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IAlgoritmoConsensoController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.AlgoritmoConsensoOutputDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;

@RestController
@RequestMapping("api/agregacion/algoritmos-consenso")
public class AlgoritmoConsensoController implements IAlgoritmoConsensoController {

    @Override
    @GetMapping
    public Flux<AlgoritmoConsensoOutputDTO> findAll() {
        return Flux.fromIterable(Arrays.stream(AlgoritmoConsenso.values()).toList())
                .map(a -> AlgoritmoConsensoOutputDTO.builder()
                        .nombre(a.toString())
                        .build()
                );
    }
}
