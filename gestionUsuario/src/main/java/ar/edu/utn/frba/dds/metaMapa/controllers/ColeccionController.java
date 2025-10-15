package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.*;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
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
        System.out.println("Hola!!! entre al endpint");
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
    public String nuevaColeccion(Model model) {
        ColeccionDTO coleccion = new ColeccionDTO();
        coleccion.setCriterioDePertenencia(new ArrayList<>());
        coleccion.setFuentes(new ArrayList<>());

        // Agregamos un criterio vacío para que aparezca un bloque de entrada
        coleccion.getCriterioDePertenencia().add(new FiltrosDTO());

        List<CategoriaDTO> categorias = categoriaService.obtenerCategorias()
                .collectList()
                .block();
        List<FuenteOutputAgregador> fuentes = fuenteService.obtenerTodasLasFuentes().collectList().block();
        System.out.println(fuentes);

        model.addAttribute("coleccion", coleccion);
        model.addAttribute("fuentes", fuentes);
        model.addAttribute("algoritmosConsenso", algoritmoDeConsensoService.obtenerAlgorimoDeConsenso().collectList().block());
        model.addAttribute("categorias", categorias);

        return "nuevaColeccion";

    }


    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<String> crearColeccion(
            @ModelAttribute ColeccionDTO coleccionDTO,
            @RequestParam(value = "fuentesSeleccionadas", required = false) List<Long> fuentesSeleccionadas
    ) {
        System.out.println("IDs de fuentes seleccionadas: " + fuentesSeleccionadas);

        return fuenteService.obtenerTodasLasFuentes()
                .collectList()
                .flatMap(fuentes -> {
                    List<FuenteOutputAgregador> fuentesSeleccionadasDTO = fuentes.stream()
                            .filter(f -> fuentesSeleccionadas != null && fuentesSeleccionadas.contains(f.getId()))
                            .toList();

                    coleccionDTO.setFuentes(fuentesSeleccionadasDTO);

                    System.out.println("Colección creada: " + coleccionDTO);

                    return coleccionesService.crearColeccion(coleccionDTO)
                            .thenReturn("redirect:/administrador?success=coleccionCreada");
                });
    }
}
