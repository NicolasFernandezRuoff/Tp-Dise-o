package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IColeccionController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion/colecciones")
public class ColeccionController implements IColeccionController {

    private final IColeccionService coleccionService;

    public ColeccionController(IColeccionService coleccionService) {
        this.coleccionService = coleccionService;
    }

    // El parámetro Authentication solo sirve si queremos sacar datos del user,
    // mas no necesario para evaluar roles, para eso ya está el PreAuthorize :D
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping()
    public Mono<ColeccionOutputDTO> crearColeccion(@Valid @RequestBody ColeccionInputDTO coleccionInput) {
        return coleccionService.createColeccion(coleccionInput);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/{id}")
    public Mono<ColeccionOutputDTO> obtenerColeccion(@PathVariable Long id) {
        return coleccionService.getColeccion(id);
    }

    @PreAuthorize("permitAll()")
    @GetMapping
    public Flux<ColeccionOutputDTO> listarColecciones() {
        return coleccionService.getAllColecciones();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping()
    public Mono<ColeccionOutputDTO> modificarColeccion(@Valid @RequestBody ColeccionInputDTO coleccionInput) {
        System.out.println("Coleccion que me llego" + coleccionInput);

        return coleccionService.updateColeccion(coleccionInput);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Mono<Void> eliminarColeccion(@PathVariable Long id) {
        return coleccionService.deleteColeccion(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/algoritmo")
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(@PathVariable Long id, @RequestBody AlgoritmoConsensoInputDTO algoritmoInput) {
        return coleccionService.modificarAlgoritmoConsenso(id, algoritmoInput);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/fuentes")
    public Mono<ColeccionOutputDTO> agregarFuente(@PathVariable Long id, @RequestBody FuenteInputDTO fuente) {
        return coleccionService.agregarFuente(id, fuente);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/fuentes")
    public Mono<ColeccionOutputDTO> quitarFuente(@PathVariable Long id, @RequestBody FuenteInputDTO fuente) {
        return coleccionService.quitarFuente(id, fuente);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/{id}/cantidad-hechos")
    public Mono<Long> getCantidadHechosDe(
            @PathVariable Long id,
            @RequestParam(required = false) List<String> categorias,
            @RequestParam(required = false) List<String> titulos,
            @RequestParam(required = false) List<String> provincias,
            @RequestParam(required = false) List<String> municipios,
            @RequestParam(required = false) List<String> localidades,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin
    ) {

        System.out.println("id: " + id);
        System.out.println("categorias: " + categorias);
        System.out.println("titulos: " + titulos);
        System.out.println("provincias: " + provincias);
        System.out.println("municipios: " + municipios);
        System.out.println("localidades: " + localidades);
        System.out.println("fechaInicio: " + fechaInicio);
        System.out.println("fechaFin: " + fechaFin);

        var log = coleccionService.getCantidadHechosDe(
                id,
                categorias,
                titulos,
                provincias,
                municipios,
                localidades,
                fechaInicio,
                fechaFin);
        System.out.println("log: " + log);
        return log;
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/{id}/foto")
    public Mono<String> obtenerFoto(@PathVariable Long id) {
        return coleccionService.obtenerFoto(id);
    }

}