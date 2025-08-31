package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IAgregacionController;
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

//    @PostMapping("/hechos")
//    public Mono<HechoDTO> saveHecho(@Valid @RequestBody HechoDTO hechoDTO) {
//        System.out.println("Se guardó el hecho:" + hechoDTO);
//        return agregacionService.saveHecho(hechoDTO);
//    }

    @GetMapping("/coleccion/{id}")
    public Mono<List<HechoDTO>> findById(@PathVariable String id) {
        return agregacionService.getHechosByColeccion(id);
    }

//    @GetMapping("/hechos")
//    public Mono<List<HechoDTO>> findAll() {
//        return agregacionService.findAll();
//    }

    // La idea es que aca se active la busqueda curada
    //TODO No sé si con solo activar el curado se resuelve, ya que se haría un re-render y buscaria de nuevo los hechos
    @GetMapping("/coleccion/{id}/curada")
    public Mono<List<HechoDTO>> activarCurado(@PathVariable String handle) {
        navegacionService.activarCurado();
        return navegacionService.buscarHechos(handle);
    }

    @PostMapping("/fuentes")
    public Mono<FuenteDTO> saveFuente(@Valid @RequestBody FuenteDTO fuenteDTO) {
        return this.agregacionService.saveFuente(fuenteDTO);
    }

}