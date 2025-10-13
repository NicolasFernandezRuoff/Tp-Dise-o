package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.service.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;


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
                                // Pasamos todas las colecciones al modelo
                                model.addAttribute("colecciones", colecciones);
                                model.addAttribute("idColeccion", null);

                                List<Map<String, String>> todasLasUbicaciones = colecciones.stream()
                                        .map(ColeccionDTO::getUbicacionesJson)
                                        .filter(Objects::nonNull)
                                        .flatMap(json -> {
                                            try {
                                                // Parsear cada JSON de ubicaciones a lista de Map
                                                ObjectMapper mapper = new ObjectMapper();
                                                List<Map<String, String>> ubicaciones = mapper.readValue(
                                                        json, new TypeReference<>() {}
                                                );
                                                return ubicaciones.stream();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                                return Stream.empty();
                                            }
                                        })
                                        .toList();

                                // Convertir la lista completa a un solo JSON
                                try {
                                    ObjectMapper mapper = new ObjectMapper();
                                    String todasLasUbicacionesJson = mapper.writeValueAsString(todasLasUbicaciones);
                                    System.out.println(todasLasUbicacionesJson);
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
            @RequestParam Long idColeccion,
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