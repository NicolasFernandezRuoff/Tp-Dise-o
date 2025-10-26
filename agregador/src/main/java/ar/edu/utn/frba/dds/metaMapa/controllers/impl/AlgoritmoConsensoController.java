package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IAlgoritmoConsensoController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.AlgoritmoConsensoOutputDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Arrays;

@RestController
@RequestMapping("api/agregacion/algoritmos-consenso")
public class AlgoritmoConsensoController implements IAlgoritmoConsensoController {

    @Override
    @GetMapping
    public Flux<String> findAll() {
        return Flux.fromIterable(Arrays.stream(AlgoritmoConsenso.values()).toList())
                .map(a -> {
                    String[] partesTipoFuente = a.toString().toLowerCase().replace("_", " ").split(" ");
                    String primeraParte = partesTipoFuente[0];
                    partesTipoFuente[0] = primeraParte.substring(0, 1).toUpperCase() + primeraParte.substring(1);
                    return partesTipoFuente[0] + " " + partesTipoFuente[1];
                });
    }
}
