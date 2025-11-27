package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IEstadisticaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;

@Controller
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticaController {

    private final IEstadisticaService estadisticaService;
    private final ICategoriaService categoriaService;
    private final IColeccionService coleccionService;

    @GetMapping
    public String estadisticas(
            @RequestParam(required = false) Long coleccionId,
            @RequestParam(required = false) Long categoriaId,
            Model model) {

        System.out.println("[EstadisticaController] DEBUG - Parámetros recibidos:");
        System.out.println("   coleccionId: " + coleccionId);
        System.out.println("   categoriaId: " + categoriaId);

        if (coleccionId != null) {
            model.addAttribute("coleccionId", coleccionId);
        }
        if (categoriaId != null) {
            model.addAttribute("categoriaId", categoriaId);
        }

        // Cargar todas las estadísticas
        try {
            System.out.println("[EstadisticaController] Cargando estadísticas por categoría...");
            model.addAttribute("estadisticasPorCategoria", estadisticaService.getEstadisticasHechosCategoriasToFront(categoriaId));
            System.out.println("[EstadisticaController] Estadísticas por categoría cargadas");
            
            System.out.println("[EstadisticaController] Cargando estadísticas por hora y categoría...");
            model.addAttribute("estadisticasHoraCategoria", estadisticaService.getEstadisticasHoraCategoriasToFront(categoriaId));
            System.out.println("[EstadisticaController] Estadísticas por hora y categoría cargadas");
            
            System.out.println("[EstadisticaController] Cargando estadísticas por provincia y categoría...");
            model.addAttribute("estadisticasProvinciaCategoria", estadisticaService.getEstadisticasProvinciaCategoriasToFront(categoriaId));
            System.out.println("[EstadisticaController] Estadísticas por provincia y categoría cargadas");
            
            System.out.println("[EstadisticaController] Cargando estadísticas por provincia y colección...");
            model.addAttribute("estadisticasProvinciaColeccion", estadisticaService.getEstadisticasProvinciaColeccionesToFront(coleccionId));
            System.out.println("[EstadisticaController] Estadísticas por provincia y colección cargadas");
            
            // Cargar categorías para los filtros
            System.out.println("[EstadisticaController] Cargando categorías...");
            model.addAttribute("categorias", categoriaService.getAllCategorias());
            System.out.println("[EstadisticaController] Categorías cargadas");
            
            // Cargar colecciones para los filtros
            System.out.println("[EstadisticaController] Cargando colecciones...");
            model.addAttribute("colecciones", coleccionService.buscarTodosLosIdsTitulosColecciones());
            System.out.println("[EstadisticaController] Colecciones cargadas");
            
            // Cargar estadísticas de spam
            System.out.println("[EstadisticaController] Cargando estadísticas de spam...");
            model.addAttribute("estadisticasSpam", estadisticaService.getEstadisticasSpam());
            System.out.println("[EstadisticaController] Estadísticas de spam cargadas");
        } catch (Exception e) {
            System.err.println("[EstadisticaController] Error al cargar las estadísticas: " + e.getMessage());
            e.printStackTrace();
            // En caso de error, cargar listas vacías
            model.addAttribute("estadisticasPorCategoria", new java.util.ArrayList<>());
            model.addAttribute("estadisticasHoraCategoria", new java.util.ArrayList<>());
            model.addAttribute("estadisticasProvinciaCategoria", new java.util.ArrayList<>());
            model.addAttribute("estadisticasSpam", new java.util.ArrayList<>());
            model.addAttribute("categorias", new java.util.ArrayList<>());
            model.addAttribute("error", "Error al cargar las estadísticas: " + e.getMessage());
        }

        return "estadisticas";
    }
}

