package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.INavegacionController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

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

    @PreAuthorize("permitAll()")
    @GetMapping(PATH_COLECCIONES + "/{idColeccion}/hechos/consensuados")
    @Override

    public Mono<List<HechoOutputDTO>> findHechosConsensuados(@PathVariable Long idColeccion,
                                                             @ModelAttribute FiltrosDTO filtrosDTO,
                                                             @RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "10") int size) {

        return this.navegacionService.findHechosConsensuados(idColeccion, filtrosDTO, page, size);

    }

    @PreAuthorize("permitAll()")
    @GetMapping(PATH_COLECCIONES + "/{idColeccion}/hechos/irrestrictos")
    @Override
    public Flux<HechoOutputDTO> findHechosIrrestrictos(@PathVariable Long idColeccion,
                                                             @RequestParam(required = false) List<String> categorias,
                                                             @RequestParam(required = false) List<String> titulos,
                                                             @RequestParam(required = false) List<String> provincias,
                                                             @RequestParam(required = false) List<String> municipios,
                                                             @RequestParam(required = false) List<String> localidades,
                                                             @RequestParam(required = false) String fechaInicio,
                                                             @RequestParam(required = false) String fechaFin,
                                                             @RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "10") int size
    ) {

        FiltrosDTO filtrosDTO = FiltrosDTO.builder()
                .categorias(categorias)
                .titulos(titulos)
                .provincias(provincias)
                .municipios(municipios)
                .localidades(localidades)
                .fechaInicio(Optional.ofNullable(fechaInicio))
                .fechaFin(Optional.ofNullable(fechaFin))
                .build();
        return this.navegacionService.findHechosIrrestrictos(idColeccion, filtrosDTO, page, size);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/hechos/{idHecho}")
    @Override
    public Mono<HechoOutputDTO> findHechoById(@PathVariable Long idHecho) {
        return navegacionService.findHechoById(idHecho);
    }
}
