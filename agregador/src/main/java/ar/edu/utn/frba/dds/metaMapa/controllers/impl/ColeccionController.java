package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IColeccionController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/agregacion/colecciones")
public class ColeccionController implements IColeccionController {

    private final IColeccionService coleccionService;

    public ColeccionController(IColeccionService coleccionService) {
        this.coleccionService = coleccionService;
    }

    @PostMapping()
    public Mono<ColeccionOutputDTO> crearColeccion(@Valid @RequestBody ColeccionInputDTO coleccionInput) {
        return coleccionService.createColeccion(coleccionInput);
    }

    @GetMapping("/{id}")
    public Mono<ColeccionOutputDTO> obtenerColeccion(@PathVariable Long id) {
        return coleccionService.getColeccion(id);
    }

    @GetMapping
    public Flux<ColeccionOutputDTO> listarColecciones() {
        return coleccionService.getAllColecciones();
    }

    @PutMapping("/{id}")
    public Mono<ColeccionOutputDTO> modificarColeccion(@PathVariable Long id, @Valid @RequestBody ColeccionInputDTO coleccionInput) {
        return coleccionService.updateColeccion(id, coleccionInput);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> eliminarColeccion(@PathVariable Long id) {
        return coleccionService.deleteColeccion(id);
    }

    @PatchMapping("/{id}/algoritmo")
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(@PathVariable Long id, @RequestBody AlgoritmoConsensoInputDTO algoritmoInput) {
        return coleccionService.modificarAlgoritmoConsenso(id, algoritmoInput);
    }

    @PostMapping("/{id}/fuentes")
    public Mono<ColeccionOutputDTO> agregarFuente(@PathVariable Long id, @RequestBody FuenteInputDTO fuente) {
       // System.out.println("Entro al postmapping de agregar fuente");
        return coleccionService.agregarFuente(id, fuente);
    }

    @DeleteMapping("/{id}/fuentes")
    public Mono<ColeccionOutputDTO> quitarFuente(@PathVariable Long id, @RequestBody FuenteInputDTO fuente) {
        return coleccionService.quitarFuente(id, fuente);
    }

}