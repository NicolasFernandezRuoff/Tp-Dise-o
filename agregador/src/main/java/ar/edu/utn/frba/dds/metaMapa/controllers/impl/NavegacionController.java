package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.INavegacionController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IConsensoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IHechosProvider;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("api/navegacion/colecciones")
public class NavegacionController implements INavegacionController {
    private final IHechosProvider hechosProvider;

    public NavegacionController(IHechosProvider hechosProvider) {
        this.hechosProvider = hechosProvider;
    }

    @GetMapping("/{coleccionId}/hechos")
    @Override
    public Mono<List<HechoDTO>> findHechosFrom(
            @PathVariable String coleccionId,
            @RequestParam(name = "modo", defaultValue = "irrestricto") ModoNavegacion modo,
            @RequestParam(name = "criterio") List<String> criteriosDePertenencias) {
        return this.hechosProvider.findHechosFrom(coleccionId, modo, criteriosDePertenencias);
    }
}
