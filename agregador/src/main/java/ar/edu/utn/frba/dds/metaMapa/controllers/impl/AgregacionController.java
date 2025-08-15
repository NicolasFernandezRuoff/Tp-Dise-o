package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.INavegacionService;
import ar.edu.utn.frba.dds.metaMapa.controller.IAgregacionController;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;


@RestController
@RequestMapping("api/agregacion")
public class AgregacionController implements IAgregacionController {
    private final IAgregacionService agregacionService;
    private final INavegacionService navegacionService;

    //TODO: No estoy seguro si debería estar en el agregacion controller, supongo que no, pero se puede reciclar asi que que más da
    public AgregacionController(IAgregacionService agregacionService, INavegacionService navegacionService) {
        this.agregacionService = agregacionService;
        this.navegacionService = navegacionService;
    }

    @PostMapping("/hechos")
    public Mono<HechoDTO> saveHecho(@Valid @RequestBody HechoDTO hechoDTO) {
        System.out.println("Se guardó el hecho:" + hechoDTO);
        return agregacionService.saveHecho(hechoDTO);
    }

    @GetMapping("/coleccion/{id}")
    public Mono<List<HechoDTO>> findById(@PathVariable String id) {
        return agregacionService.getHechosByColeccion(id);
    }

    @GetMapping("/hechos")
    public Mono<List<HechoDTO>> findAll() {
        return agregacionService.findAll();
    }

    // La idea es que aca se active la busqueda curada
    //TODO
    @GetMapping("/coleccion/{id}/curada")
    public Mono<List<HechoDTO>> activarCurado(@PathVariable String handle) {
        return navegacionService.buscarHechos(handle);
    }

    @PostMapping("/fuentes")
    public Mono<FuenteDTO> saveFuente(@Valid @RequestBody FuenteDTO fuenteDTO) {
        return this.agregacionService.saveFuente(fuenteDTO);
    }

}