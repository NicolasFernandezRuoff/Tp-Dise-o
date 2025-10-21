package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IEstadisticaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorHoraYCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorProvinciaYColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoProvinciaCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticaService;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorHechosAdapter;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@RestController
@RequestMapping("api/estadisticas")
@org.springframework.stereotype.Component("estadisticaRestController")
public class EstadisticaController implements IEstadisticaController {
    private final EstadisticasHechoProvinciaCategoriaService estadisticasHechoProvinciaCategoriaService;
    private final EstadisticasHechoPorCategoriaService estadisticasHechoPorCategoriaService;
    private final EstadisticasHechoPorHoraYCategoriaService estadisticasHechoPorHoraYCategoriaService;
    private final EstadisticasHechoPorProvinciaYColeccionService estadisticasHechoPorProvinciaYColeccionService;
    private final EstadisticaService estadisticaService;

    public EstadisticaController(EstadisticasHechoProvinciaCategoriaService estadisticasHechoProvinciaCategoriaService,
                                 EstadisticasHechoPorCategoriaService estadisticasHechoPorCategoriaService,
                                 EstadisticasHechoPorHoraYCategoriaService estadisticasHechoPorHoraYCategoriaService,
                                 EstadisticasHechoPorProvinciaYColeccionService estadisticasHechoPorProvinciaYColeccionService,
                                 EstadisticaService estadisticaService) {
        this.estadisticasHechoPorCategoriaService = estadisticasHechoPorCategoriaService;
        this.estadisticasHechoPorProvinciaYColeccionService = estadisticasHechoPorProvinciaYColeccionService;
        this.estadisticasHechoProvinciaCategoriaService = estadisticasHechoProvinciaCategoriaService;
        this.estadisticasHechoPorHoraYCategoriaService = estadisticasHechoPorHoraYCategoriaService;
        this.estadisticaService = estadisticaService;
    }

    @PostMapping("/hora-categoria")
    public List<IEstadisticaDTO> getEstadisticasPorHoraYCategoria(@RequestBody CategoriaInputDTO categoria) {
        return estadisticasHechoPorHoraYCategoriaService.getEstadisticasPorHoraYCategoria(categoria);
    }

    @PostMapping("/categoria")
    public List<IEstadisticaDTO> getEstadisticasPorCategoria(@RequestBody CategoriaInputDTO categoria) {
        return this.estadisticasHechoPorCategoriaService.getEstadisticasPorCategoria(categoria);
    }

    @PostMapping("/prov-categoria")
    public List<IEstadisticaDTO> getEstadisticas(@RequestBody List<CategoriaInputDTO> categorias) {
        return this.estadisticasHechoProvinciaCategoriaService.getEstadisticasProvinciaYCategoria(categorias);
    }

    @PostMapping("/prov-colec")
    public List<IEstadisticaDTO> getEstadisticasPorProvinciaPorColeccion(@RequestBody ColeccionInputDTO coleccion) {
        return this.estadisticasHechoPorProvinciaYColeccionService.getEstadisticasPorProvinciaPorColeccion(coleccion);
    }

    @GetMapping("/actualizar")
    public String actualizarEstadisticas() {
        try {
            ProcesadorEstadisticasHechos procesadorHechos = new ProcesadorEstadisticasHechos();
            ProcesadorEstadisticasSolicitudes procesadorSolicitudes = new ProcesadorEstadisticasSolicitudes();
            
            procesadorHechos.obtenerEstadisticas();
            procesadorSolicitudes.obtenerEstadisticas();
            
            estadisticaService.actualizarEstadisticas(procesadorHechos, procesadorSolicitudes);
            
            return "Estadísticas actualizadas exitosamente";
        } catch (Exception e) {
            return "Error al actualizar estadísticas: " + e.getMessage();
        }
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Servicio de estadísticas funcionando correctamente en puerto 8086";
    }

    @GetMapping("/test-conexion-agregador")
    public String testConexionAgregador() {
        try {
            HttpAgregadorHechosAdapter adapter = HttpAgregadorHechosAdapter.getInstance();
            // Intentar obtener hechos del agregador
            var hechos = adapter.getHechos();
            return "Conexión exitosa con agregador. Hechos encontrados: " + hechos.size();
        } catch (Exception e) {
            return "Error conectando con agregador: " + e.getMessage();
        }
    }

    @GetMapping("/spam")
    public List<IEstadisticaDTO> getEstadisticasSpam() {
        return estadisticaService.getEstadisticasSpam();
    }

    @GetMapping("/debug")
    public String debugInfo() {
        try {
            StringBuilder info = new StringBuilder();
            info.append("=== DEBUG INFO ===\n");
            
            // Test conexión con agregador
            try {
                HttpAgregadorHechosAdapter adapter = HttpAgregadorHechosAdapter.getInstance();
                var hechos = adapter.getHechos();
                info.append(" Agregador: Conexión OK, hechos: ").append(hechos != null ? hechos.size() : 0).append("\n");
            } catch (Exception e) {
                info.append(" Agregador: Error - ").append(e.getMessage()).append("\n");
            }
            
            // Test categorías
            try {
                var categorias = estadisticasHechoPorCategoriaService.getEstadisticasPorCategoria(new CategoriaInputDTO("Test", 1L));
                info.append(" Categorías: ").append(categorias != null ? categorias.size() : 0).append(" estadísticas encontradas\n");
            } catch (Exception e) {
                info.append(" Categorías: Error - ").append(e.getMessage()).append("\n");
            }
            
            return info.toString();
        } catch (Exception e) {
            return "Error en debug: " + e.getMessage();
        }
    }

}
