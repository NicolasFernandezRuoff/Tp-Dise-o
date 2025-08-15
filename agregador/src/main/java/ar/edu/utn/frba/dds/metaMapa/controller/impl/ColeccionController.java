package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.dtos.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion/colecciones")
public class ColeccionController {

    private final IColeccionService coleccionService;

    public ColeccionController(IColeccionService coleccionService) {
        this.coleccionService = coleccionService;
    }

    // Crear una colección
    @PostMapping()
    public Mono<ColeccionOutputDTO> crearColeccion(@Valid @RequestBody ColeccionInputDTO coleccionInput) {
        return coleccionService.createColeccion(coleccionInput);
    }

    // Obtener una colección por ID
    @GetMapping("/{id}")
    public Mono<ColeccionOutputDTO> obtenerColeccion(@PathVariable String id) {
        return coleccionService.getColeccion(id);
    }

    // Listar todas las colecciones
    @GetMapping
    public Flux<ColeccionOutputDTO> listarColecciones() {
        return coleccionService.getAllColecciones();
    }

    // Modificar una colección (datos generales)
    @PutMapping("/{id}")
    public Mono<ColeccionOutputDTO> modificarColeccion(@PathVariable String id, @Valid @RequestBody ColeccionInputDTO coleccionInput) {
        return coleccionService.updateColeccion(id, coleccionInput);
    }

    @GetMapping

    // Eliminar una colección
    @DeleteMapping("/{id}")
    public Mono<Void> eliminarColeccion(@PathVariable String id) {
        return coleccionService.deleteColeccion(id);
    }

    // Modificar el algoritmo de consenso de una colección
    @PatchMapping("/{id}/algoritmo")
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(@PathVariable String id, @RequestBody AlgoritmoConsensoInputDTO algoritmoInput) {
        return coleccionService.modificarAlgoritmoConsenso(id, algoritmoInput);
    }

    // Agregar una fuente a una colección
    @PostMapping("/{id}/fuentes")
    public Mono<ColeccionOutputDTO> agregarFuente(@PathVariable String id, @RequestBody Fuente fuente) {
        return coleccionService.agregarFuente(id, fuente);
    }

    // Quitar una fuente de una colección
    @DeleteMapping("/{id}/fuentes")
    public Mono<ColeccionOutputDTO> quitarFuente(@PathVariable String id, @RequestBody Fuente fuente) {
        return coleccionService.quitarFuente(id, fuente);
    }

//    @GetMapping("/{id}/hechos")
//    public Mono<List<HechoDTO>> getAllHechosByCollection(@PathVariable String id){
//        return coleccionService.getAllHechosByCollection(id);
//    }
}