package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.INavegacionController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion/navegacion")
public class NavegacionController implements INavegacionController {
    private final INavegacionService navegacionService;
    private final String PATH_COLECCIONES = "/colecciones";

    public NavegacionController(INavegacionService navegacionService) {
        this.navegacionService = navegacionService;
    }

    @GetMapping("/healthCheck")
    public String healthCheck() {
        return "OK!";
    }

    // No necesita autenticación
    @PreAuthorize("permitAll()")
    @GetMapping(PATH_COLECCIONES + "/{idColeccion}/hechos/consensuados")
    @Override
    public Mono<List<HechoOutputDTO>> findHechosConsensuados(@PathVariable Long idColeccion,
                                                             FiltrosDTO filtrosDTO) {
        return this.navegacionService.findHechosConsensuados(idColeccion, filtrosDTO);
    }

    // No necesita autenticación
    @PreAuthorize("permitAll()")
    @GetMapping(PATH_COLECCIONES + "/{idColeccion}/hechos/irrestrictos")
    @Override
    public Mono<List<HechoOutputDTO>> findHechosIrrestrictos(@PathVariable Long idColeccion,
                                                             FiltrosDTO filtrosDTO) {
        return this.navegacionService.findHechosIrrestrictos(idColeccion, filtrosDTO);
    }

    // No necesita autenticación
    @PreAuthorize("permitAll()")
    @GetMapping("/hechos/{idHecho}")
    @Override
    public Mono<HechoOutputDTO> findHechoById(@PathVariable Long idHecho) {
        return navegacionService.findHechoById(idHecho);
    }
}
