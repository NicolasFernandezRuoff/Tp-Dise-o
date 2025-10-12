package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.service.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

@Controller
@RequestMapping("/colecciones")
@RequiredArgsConstructor
public class ColeccionController {

    private final IColeccionesService coleccionesService;
    private final ICategoriaService categoriaService;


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
        return Mono.just("hechoDetalle");
    }
}
