package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.service.impl.EstadisticaService;
import ar.edu.utn.frba.dds.metaMapa.service.impl.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticaController {

    private final EstadisticaService estadisticaService;


    @GetMapping
    public String estadisticas(
            @RequestParam(required = false) Long coleccionId,
            @RequestParam(required = false) Long categoriaId,
            Model model) {

        if (coleccionId != null) {
            model.addAttribute("coleccionId", coleccionId);
        }
        if (categoriaId != null) {
            model.addAttribute("categoriaId", categoriaId);
        }

        // Cargar todas las estadísticas
        try {
            model.addAttribute("estadisticasPorCategoria", estadisticaService.getEstadisticasHechosCategoriasToFront());
            model.addAttribute("estadisticasHoraCategoria", estadisticaService.getEstadisticasHoraCategoriasToFront());
            model.addAttribute("estadisticasProvinciaCategoria", estadisticaService.getEstadisticasProvinciaCategoriasToFront());
            
            if (coleccionId != null) {
                model.addAttribute("estadisticasProvinciaColeccion", estadisticaService.getEstadisticasProvinciaColeccionesToFront(coleccionId));
            }
            
            // Cargar categorías para los filtros
            model.addAttribute("categorias", estadisticaService.obtenerCategorias());
        } catch (Exception e) {
            // En caso de error, cargar listas vacías
            model.addAttribute("estadisticasPorCategoria", new java.util.ArrayList<>());
            model.addAttribute("estadisticasHoraCategoria", new java.util.ArrayList<>());
            model.addAttribute("estadisticasProvinciaCategoria", new java.util.ArrayList<>());
            model.addAttribute("categorias", new java.util.ArrayList<>());
            model.addAttribute("error", "Error al cargar las estadísticas: " + e.getMessage());
        }

        return "estadisticas";
    }

}
