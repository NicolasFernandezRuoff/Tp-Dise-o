package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.dtos.input.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.input.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.EstadisticaService;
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
    private final CategoriaService categoriaService;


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

        model.addAttribute("estadisticasPorCategoria", estadisticaService.getEstadisticasHechosCategoriasToFront());

        return "estadisticas";
    }

}
