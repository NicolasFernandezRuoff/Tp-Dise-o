package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.*;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/colecciones")
@RequiredArgsConstructor
public class ColeccionController {

    private final IColeccionesService coleccionesService;
    private final ICategoriaService categoriaService;
    private final IAlgoritmoDeConsensoService algoritmoDeConsensoService;
    private final IFuenteService fuenteService;
    private final IHechoService hechoService;


    @GetMapping("/{id}")
    public Mono<String> verColeccion(
            @PathVariable Long id,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) String latitud,
            @RequestParam(required = false) String longitud,
            Model model
    ) {
        FiltrosDTO filtros = new FiltrosDTO();
        filtros.setCategoria(categoria);
        filtros.setTitulo(titulo);
        filtros.setFechaInicio(fechaInicio);
        filtros.setFechaFin(fechaFin);
        filtros.setLatitud(latitud);
        filtros.setLongitud(longitud);

        return categoriaService.obtenerCategorias()
                .collectList()
                .flatMap(categorias ->
                        coleccionesService.obtenerColeccionPorIdConFiltro(id, filtros)
                                .doOnNext(coleccion -> {
                                    model.addAttribute("coleccion", coleccion);
                                    model.addAttribute("categorias", categorias);
                                    model.addAttribute("param", filtros);
                                })
                                .then(Mono.just("coleccion"))
                );
    }

    @GetMapping("/{idColeccion}/hecho/{idHecho}")
    public Mono<String> verHecho(
            @PathVariable Long idColeccion,
            @PathVariable Long idHecho,
            Model model
    ) {
        // En el futuro: traer el hecho concreto
        model.addAttribute("idColeccion", idColeccion);
        model.addAttribute("idHecho", idHecho);


        return this.hechoService.conseguirHechoPorColeccion(idHecho)
                .flatMap(hecho -> {
                    model.addAttribute("hecho", hecho);
                    return Mono.just("hechoPorColeccion");
                })
                .switchIfEmpty(Mono.defer(() -> {
                    return Mono.just("error/403");
                }));
    }

    @GetMapping("/nuevaColeccion")
    public Mono<String> nuevaColeccion(Model model) {
        return algoritmoDeConsensoService.obtenerAlgorimoDeConsenso()
                .collectList()
                .flatMap(algoritmos -> {
                    model.addAttribute("algoritmosConsenso", algoritmos);
                    return fuenteService.obtenerTodasLasFuentes()
                            .collectList()
                            .flatMap(fuentes -> {
                                model.addAttribute("fuentes", fuentes);
                                model.addAttribute("coleccion", new Object());
                                return Mono.just("nuevaColeccion");
                            });
                });
    }

    @PostMapping("/crear")
    public Mono<String> crearColeccion(
            @RequestParam String titulo,
            @RequestParam String descripcion,
            @RequestParam String algoritmoConsenso,
            @RequestParam(required = false) String criterioPertenencia,
            @RequestParam List<Long> fuentesSeleccionadas
    ) {
        return fuenteService.obtenerTodasLasFuentes()
                .collectList()
                .flatMap(fuentes -> {
                    List<FuenteOutputAgregador> fuentesSeleccionadasDTO = fuentes.stream()
                            .filter(f -> fuentesSeleccionadas.contains(f.getIdFuente()))
                            .toList();


                    ColeccionDTO nuevaColeccion = new ColeccionDTO();
                    nuevaColeccion.setTitulo(titulo);
                    nuevaColeccion.setDescripcion(descripcion);
                    nuevaColeccion.setAlgoritmoConsenso(algoritmoConsenso);
                    nuevaColeccion.setCategoria(criterioPertenencia);
                    nuevaColeccion.setFuentes(fuentesSeleccionadasDTO);


                    return coleccionesService.crearColeccion(nuevaColeccion)
                            .thenReturn("redirect:/administrador?success=coleccionCreada");
                });
    }
}
