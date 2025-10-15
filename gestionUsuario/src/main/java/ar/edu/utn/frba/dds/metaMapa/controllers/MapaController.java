package ar.edu.utn.frba.dds.metaMapa.controllers;


import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.service.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;



@Controller
@RequestMapping("/mapa")
@RequiredArgsConstructor
public class MapaController {

    private final ICategoriaService categoriaService;
    private final IColeccionesService coleccionService;

    @GetMapping("")
    public Mono<String> mapaPrincipal(Model model) {
        return categoriaService.obtenerCategorias()
                .collectList()
                .flatMap(categorias -> {
                    model.addAttribute("categorias", categorias);

                    return coleccionService.obtenerColecciones()
                            .collectList()
                            .flatMap(colecciones -> {
                                model.addAttribute("colecciones", colecciones);
                                model.addAttribute("idColeccion", null);

                                List<Map<String, Object>> todasLasUbicaciones = colecciones.stream()
                                        .filter(c -> c.getHechosPorColeccion() != null)
                                        .flatMap(c ->
                                                c.getHechosPorColeccion().stream()
                                                        .filter(h -> h.getUbicacion() != null)
                                                        .map(h -> {
                                                            Map<String, Object> mapa = new HashMap<>();
                                                            mapa.put("idColeccion", c.getId());
                                                            mapa.put("idHecho", h.getId());
                                                            mapa.put("latitud", h.getUbicacion().getLatitud());
                                                            mapa.put("longitud", h.getUbicacion().getLongitud());
                                                            mapa.put("titulo", h.getTitulo());
                                                            mapa.put("descripcion", h.getDescripcion());
                                                            mapa.put("imagen", (h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                                                                    ? h.getMultimedia().get(0)
                                                                    : null);
                                                            return mapa;
                                                        })
                                        )
                                        .toList();

                                try {
                                    ObjectMapper mapper = new ObjectMapper();
                                    String todasLasUbicacionesJson = mapper.writeValueAsString(todasLasUbicaciones);
                                    model.addAttribute("todasLasUbicacionesJson", todasLasUbicacionesJson);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    model.addAttribute("todasLasUbicacionesJson", "[]");
                                }

                                return Mono.just("mapa");
                            });
                });
    }


    @GetMapping("/filtrado")
    public Mono<String> filtrar(
            @RequestParam(required = false) Long idColeccion,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            Model model
    ) {
        FiltrosDTO filtro = new FiltrosDTO();
        filtro.setCategoria(categoria);
        filtro.setTitulo(titulo);
        filtro.setFechaInicio(fechaInicio);
        filtro.setFechaFin(fechaFin);

        System.out.println(filtro);

        return categoriaService.obtenerCategorias()
                .collectList()
                .flatMap(categorias -> {
                    model.addAttribute("categorias", categorias);

                    return coleccionService.obtenerColeccionPorIdConFiltro(idColeccion, filtro)
                            .flatMap(coleccionFiltrada -> {
                                // Aunque sea una sola, la vista espera "colecciones"
                                model.addAttribute("colecciones", List.of(coleccionFiltrada));
                                model.addAttribute("idColeccion", idColeccion);
                                model.addAttribute("categoria", categoria);
                                model.addAttribute("titulo", titulo);
                                model.addAttribute("fechaInicio", fechaInicio);
                                model.addAttribute("fechaFin", fechaFin);

                                return Mono.just("mapa");
                            });
                });
    }
}