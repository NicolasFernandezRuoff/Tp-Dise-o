package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.INavegacionController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechosProvider;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("api/navegacion/colecciones")
public class NavegacionController implements INavegacionController {
    private final INavegacionService navegacionService;

    public NavegacionController(INavegacionService navegacionService) {
        this.navegacionService = navegacionService;
    }

    @GetMapping("/{idColeccion}/hechos/irrestrictos")
    @Override
    public Mono<List<HechoDTO>> findHechosConsensuados(@PathVariable String coleccionId,
                                                       FiltrosDTO filtrosDTO) {
        return this.navegacionService.findHechosConsensuados(coleccionId, filtrosDTO);
    }

    @GetMapping("/{idColeccion}/hechos/consensuados")
    @Override
    public Mono<List<HechoDTO>> findHechosIrrestrictos(String coleccionId,
                                                       FiltrosDTO filtrosDTO) {
        return this.navegacionService.findHechosIrrestrictos(coleccionId, filtrosDTO);
    }
}
