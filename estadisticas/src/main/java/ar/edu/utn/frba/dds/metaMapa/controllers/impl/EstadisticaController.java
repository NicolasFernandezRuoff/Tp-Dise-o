package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IEstadisticaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorHoraYCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorProvinciaYColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoProvinciaCategoriaService;
import org.springframework.security.access.prepost.PreAuthorize;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticaService;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorHoraYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaSolicitudesSpamRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
    private final EstadisticaHechosPorCategoriaRepository estadisticaHechosPorCategoriaRepository;
    private final EstadisticaHechosPorHoraYCategoriaRepository estadisticaHechosPorHoraYCategoriaRepository;
    private final EstadisticaHechosPorProvinciaYCategoriaRepository estadisticaHechosPorProvinciaYCategoriaRepository;
    private final EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository;
    private final EstadisticaSolicitudesSpamRepository estadisticasSolicitudesSpamService;
    private final ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos httpAgregadorHechosAdapter;
    private final ProcesadorEstadisticasHechos procesadorEstadisticasHechos;

    public EstadisticaController(EstadisticasHechoProvinciaCategoriaService estadisticasHechoProvinciaCategoriaService,
                                 EstadisticasHechoPorCategoriaService estadisticasHechoPorCategoriaService,
                                 EstadisticasHechoPorHoraYCategoriaService estadisticasHechoPorHoraYCategoriaService,
                                 EstadisticasHechoPorProvinciaYColeccionService estadisticasHechoPorProvinciaYColeccionService,
                                 EstadisticaService estadisticaService,
                                 EstadisticaHechosPorCategoriaRepository estadisticaHechosPorCategoriaRepository,
                                 EstadisticaHechosPorHoraYCategoriaRepository estadisticaHechosPorHoraYCategoriaRepository,
                                 EstadisticaHechosPorProvinciaYCategoriaRepository estadisticaHechosPorProvinciaYCategoriaRepository,
                                 EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository,
                                 EstadisticaSolicitudesSpamRepository estadisticasSolicitudesSpamService,
                                 ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos httpAgregadorHechosAdapter,
                                 ProcesadorEstadisticasHechos procesadorEstadisticasHechos) {
        this.estadisticasHechoPorCategoriaService = estadisticasHechoPorCategoriaService;
        this.estadisticasHechoPorProvinciaYColeccionService = estadisticasHechoPorProvinciaYColeccionService;
        this.estadisticasHechoProvinciaCategoriaService = estadisticasHechoProvinciaCategoriaService;
        this.estadisticasHechoPorHoraYCategoriaService = estadisticasHechoPorHoraYCategoriaService;
        this.estadisticaService = estadisticaService;
        this.estadisticaHechosPorCategoriaRepository = estadisticaHechosPorCategoriaRepository;
        this.estadisticaHechosPorHoraYCategoriaRepository = estadisticaHechosPorHoraYCategoriaRepository;
        this.estadisticaHechosPorProvinciaYCategoriaRepository = estadisticaHechosPorProvinciaYCategoriaRepository;
        this.estadisticaHechosPorProvinciaYColeccionRepository = estadisticaHechosPorProvinciaYColeccionRepository;
        this.estadisticasSolicitudesSpamService = estadisticasSolicitudesSpamService;
        this.httpAgregadorHechosAdapter = httpAgregadorHechosAdapter;
        this.procesadorEstadisticasHechos = procesadorEstadisticasHechos;
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/hora-categoria")
    public Flux<IEstadisticaDTO> getEstadisticasPorHoraYCategoria(@RequestBody CategoriaInputDTO categoria) {
        List<IEstadisticaDTO> lista = estadisticasHechoPorHoraYCategoriaService.getEstadisticasPorHoraYCategoria(categoria);
        return Flux.fromIterable(lista);
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/categoria")
    public Flux<IEstadisticaDTO> getEstadisticasPorCategoria(@RequestBody CategoriaInputDTO categoria) {
        List<IEstadisticaDTO> lista = this.estadisticasHechoPorCategoriaService.getEstadisticasPorCategoria(categoria);
        return Flux.fromIterable(lista);
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/prov-categoria")
    public Flux<IEstadisticaDTO> getEstadisticas(@RequestBody List<CategoriaInputDTO> categorias) {
        List<IEstadisticaDTO> lista =this.estadisticasHechoProvinciaCategoriaService.getEstadisticasProvinciaYCategoria(categorias);
        return Flux.fromIterable(lista);
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/prov-colec")
    public Flux<IEstadisticaDTO> getEstadisticasPorProvinciaPorColeccion(@RequestBody ColeccionInputDTO coleccion) {
        List<IEstadisticaDTO> lista = this.estadisticasHechoPorProvinciaYColeccionService.getEstadisticasPorProvinciaPorColeccion(coleccion);
        return Flux.fromIterable(lista);
    }

    @GetMapping("/actualizar")
    public Mono<String> actualizarEstadisticas() {
        try {
            ProcesadorEstadisticasSolicitudes procesadorSolicitudes = new ProcesadorEstadisticasSolicitudes();
            
            procesadorEstadisticasHechos.obtenerEstadisticas();
            procesadorSolicitudes.obtenerEstadisticas();
            
            estadisticaService.actualizarEstadisticas(procesadorEstadisticasHechos, procesadorSolicitudes);
            
            return Mono.just("Estadísticas actualizadas exitosamente");
        } catch (Exception e) {
            return Mono.just("Error al actualizar estadísticas: " + e.getMessage());
        }
    }

    @GetMapping("/health")
    public Mono<String> healthCheck() {
        return Mono.just("Servicio de estadísticas funcionando correctamente en puerto 8086");
    }

    @GetMapping("/test-conexion-agregador")
    public Mono<String> testConexionAgregador() {
        try {
            // Intentar obtener hechos del agregador
            var hechos = httpAgregadorHechosAdapter.getHechos();
            return Mono.just("Conexión exitosa con agregador. Hechos encontrados: " + hechos.size());
        } catch (Exception e) {
            return Mono.just("Error conectando con agregador: " + e.getMessage());
        }
    }

    @GetMapping("/spam")
    public Flux<IEstadisticaDTO> getEstadisticasSpam() {
        return Flux.fromIterable(estadisticaService.getEstadisticasSpam());
    }

    @GetMapping("/debug")
    public Mono<String> debugInfo() {
        try {
            StringBuilder info = new StringBuilder();
            info.append("=== DEBUG INFO ===\n");
            
            // Test conexión con agregador
            try {
                var hechos = httpAgregadorHechosAdapter.getHechos();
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
            
            return Mono.just(info.toString());
        } catch (Exception e) {
            return Mono.just("Error en debug: " + e.getMessage());
        }
    }

    @GetMapping("/debug-db")
    public Mono<String> debugDatabase() {
        try {
            StringBuilder info = new StringBuilder();
            info.append("=== DATABASE DEBUG INFO ===\n");
            
            // Contar registros en cada tabla
            try {
                var estadisticasCategoria = estadisticaHechosPorCategoriaRepository.findAll();
                info.append(" Estadísticas por categoría en BD: ").append(estadisticasCategoria.size()).append("\n");
                
                // Mostrar detalles de las primeras 10 estadísticas
                estadisticasCategoria.stream().limit(10).forEach(est -> {
                    info.append("   - ").append(est.getCategoria().getNombre())
                        .append(" (ID: ").append(est.getCategoria().getId())
                        .append(") - Cantidad: ").append(est.getCantidadHechos())
                        .append(" - Fecha: ").append(est.getFechaElaboracion()).append("\n");
                });
                
                if (estadisticasCategoria.size() > 10) {
                    info.append("   ... y ").append(estadisticasCategoria.size() - 10).append(" más\n");
                }
                
            } catch (Exception e) {
                info.append(" Error contando estadísticas por categoría: ").append(e.getMessage()).append("\n");
            }
            
            return Mono.just(info.toString());
        } catch (Exception e) {
            return Mono.just("Error en debug de BD: " + e.getMessage());
        }
    }

    @GetMapping("/limpiar-db")
    public Mono<String> limpiarBaseDatos() {
        try {
            System.out.println("[EstadisticaController] Limpiando base de datos de estadísticas...");
            
            estadisticaHechosPorCategoriaRepository.deleteAll();
            estadisticaHechosPorHoraYCategoriaRepository.deleteAll();
            estadisticaHechosPorProvinciaYCategoriaRepository.deleteAll();
            estadisticaHechosPorProvinciaYColeccionRepository.deleteAll();
            estadisticasSolicitudesSpamService.deleteAll();
            
            System.out.println("[EstadisticaController] Base de datos limpiada exitosamente");
            return Mono.just("Base de datos de estadísticas limpiada exitosamente");
        } catch (Exception e) {
            System.err.println("[EstadisticaController] Error limpiando BD: " + e.getMessage());
            return Mono.just("Error limpiando base de datos: " + e.getMessage());
        }
    }

}
