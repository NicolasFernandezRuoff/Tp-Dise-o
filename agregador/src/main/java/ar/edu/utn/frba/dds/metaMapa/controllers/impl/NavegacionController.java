package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.INavegacionController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion/navegacion/colecciones")
public class NavegacionController implements INavegacionController {
    private final INavegacionService navegacionService;

    public NavegacionController(INavegacionService navegacionService) {
        this.navegacionService = navegacionService;
    }

    @GetMapping("/healthCheck")
    public String healthCheck() {
        return "OK!";
    }

    @GetMapping("/{idColeccion}/hechos/consensuados")
    @Override
    public Mono<List<HechoOutputDTO>> findHechosConsensuados(@PathVariable Long idColeccion,
                                                             FiltrosDTO filtrosDTO) {
        Mono<List<HechoOutputDTO>> hechosMono = this.navegacionService.findHechosConsensuados(idColeccion, filtrosDTO);
        hechosMono
                .doOnSuccess(hechos -> {
                    System.out.println("CONSENSUADOS CANTIDAD: " + hechos.size());
                })
                .subscribe();
        return hechosMono;
    }

    @GetMapping("/{idColeccion}/hechos/irrestrictos")
    @Override
    public Mono<List<HechoOutputDTO>> findHechosIrrestrictos(@PathVariable Long idColeccion,
                                                             FiltrosDTO filtrosDTO) {
        Mono<List<HechoOutputDTO>> hechosMono = this.navegacionService.findHechosIrrestrictos(idColeccion, filtrosDTO);
        hechosMono
                .doOnSuccess(hechos -> {
                    System.out.println("IRRESTRICTOS CANTIDAD: " + hechos.size());
                })
                .subscribe();
        return hechosMono;
    }
}
