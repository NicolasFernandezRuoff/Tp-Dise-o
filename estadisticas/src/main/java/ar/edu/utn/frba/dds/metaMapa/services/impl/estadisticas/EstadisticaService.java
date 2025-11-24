package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.*;
import ar.edu.utn.frba.dds.metaMapa.services.impl.CsvExportService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticaService;
import io.sentry.Sentry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class EstadisticaService implements IEstadisticaService {
    private static final Logger logger = LoggerFactory.getLogger(EstadisticaService.class);
    @Autowired
    private EstadisticaHechosPorCategoriaRepository estadisticaHechosPorCategoriaRepository;

    @Autowired
    private EstadisticaHechosPorHoraYCategoriaRepository estadisticaHechosPorHoraYCategoriaRepository;

    @Autowired
    private EstadisticaHechosPorProvinciaYCategoriaRepository estadisticaHechosPorProvinciaYCategoriaRepository;

    @Autowired
    private EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository;

    @Autowired
    private EstadisticaSolicitudesSpamRepository estadisticasSolicitudesSpamRepository;

    public void actualizarEstadisticas(ProcesadorEstadisticasHechos procesadorEstadisticasHechos,
                                       ProcesadorEstadisticasSolicitudes procesadorEstadisticasSolicitudes) {
        logger.info("[Estadisticas.EstadisticaService] Iniciando actualización de estadísticas en base de datos...");

        try {
            var estadisticasCategorias = procesadorEstadisticasHechos.getEstadisticasHechosCategorias();
            logger.info("[Estadisticas.EstadisticaService] Guardando estadísticas por categoría: {}", estadisticasCategorias != null ? estadisticasCategorias.size() : 0);

            // DEBUG: Mostrar detalles de cada estadística por categoría
            if (estadisticasCategorias != null) {
                System.out.println(" [EstadisticaService] DEBUG - Detalles de estadísticas por categoría:");
                estadisticasCategorias.forEach(est -> {
                    System.out.println("   - Categoría: " + est.getCategoria().getNombre() + " (ID: " + est.getCategoria().getId() + ") - Cantidad: " + est.getCantidadHechos());
                });
            }

            estadisticaHechosPorCategoriaRepository.saveAll(estadisticasCategorias);

            var estadisticasHoraCategoria = procesadorEstadisticasHechos.getEstadisticasHechosHoraCategorias();
            logger.info("[Estadisticas.EstadisticaService] Guardando estadísticas por hora y categoría: {}", estadisticasHoraCategoria != null ? estadisticasHoraCategoria.size() : 0);
            estadisticaHechosPorHoraYCategoriaRepository.saveAll(estadisticasHoraCategoria);

            logger.info("[Estadisticas.EstadisticaService] Guardando estadística de spam...");
            estadisticasSolicitudesSpamRepository.save(procesadorEstadisticasSolicitudes.getEstadisticaSpam());

            var estadisticasProvinciaCategoria = procesadorEstadisticasHechos.getEstadisticasHechosProvinciaCategorias();
            logger.info("[Estadisticas.EstadisticaService] Guardando estadísticas por provincia y categoría: {}", estadisticasProvinciaCategoria != null ? estadisticasProvinciaCategoria.size() : 0);

            // DEBUG: Mostrar detalles de cada estadística por provincia y categoría
            if (estadisticasProvinciaCategoria != null && !estadisticasProvinciaCategoria.isEmpty()) {
                System.out.println(" [EstadisticaService] DEBUG - Detalles de estadísticas por provincia y categoría:");
                int contadorConHechos = 0;
                long totalHechos = 0;
                for (var est : estadisticasProvinciaCategoria) {
                    if (est.getCantidadHechos() > 0) {
                        contadorConHechos++;
                        totalHechos += est.getCantidadHechos();
                        System.out.println("   - Categoría: " + est.getCategoria().getNombre() +
                                " (ID: " + est.getCategoria().getId() + "), Provincia: " +
                                est.getNombreProvincia() + ", Cantidad: " + est.getCantidadHechos());
                    }
                }
                logger.info("[Estadisticas.EstadisticaService] Total de estadísticas con hechos > 0: {} de {}", contadorConHechos, estadisticasProvinciaCategoria.size());
                logger.info("[Estadisticas.EstadisticaService] Total de hechos contados: {}", totalHechos);

                // Mostrar algunas estadísticas con cantidad 0 para debug
                int muestrasCero = 0;
                for (var est : estadisticasProvinciaCategoria) {
                    if (est.getCantidadHechos() == 0 && muestrasCero < 5) {
                        System.out.println("   [EJEMPLO CANTIDAD 0] Categoría: " + est.getCategoria().getNombre() +
                                " (ID: " + est.getCategoria().getId() + "), Provincia: " + est.getNombreProvincia());
                        muestrasCero++;
                    }
                }
            }

            estadisticaHechosPorProvinciaYCategoriaRepository.saveAll(estadisticasProvinciaCategoria);

            var estadisticasProvinciaColeccion = procesadorEstadisticasHechos.getEstadisticasHechosProvinciasColecciones();
            logger.info("[Estadisticas.EstadisticaService] Guardando estadísticas por provincia y colección: {}", estadisticasProvinciaColeccion != null ? estadisticasProvinciaColeccion.size() : 0);
            estadisticaHechosPorProvinciaYColeccionRepository.saveAll(estadisticasProvinciaColeccion);

            logger.info("[Estadisticas.EstadisticaService] Estadísticas actualizadas exitosamente en base de datos");
        } catch (Exception e) {
            logger.info("[Estadisticas.EstadisticaService] Error al actualizar estadísticas: {}", e.getMessage());
            Sentry.captureException(e);
            throw e;
        }
    }

    public List<IEstadisticaDTO> getEstadisticasSpam() {
        try {
            System.out.println("[EstadisticaService] Obteniendo estadísticas de spam...");
            var estadisticas = estadisticasSolicitudesSpamRepository.findAll();
            System.out.println("[EstadisticaService] Estadísticas de spam encontradas: " + estadisticas.size());

            return estadisticas.stream()
                    .map(estadistica -> {
                        try {
                            return ar.edu.utn.frba.dds.metaMapa.services.mappers.EstadisticaMapper.toDTO(estadistica);
                        } catch (Exception e) {
                            System.err.println("[EstadisticaService] Error mapeando estadística de spam: " + e.getMessage());
                            e.printStackTrace();
                            return null;
                        }
                    })
                    .filter(dto -> dto != null)
                    .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            logger.error("[Estadisticas.EstadisticaService] Error obteniendo estadísticas de spam: " + e.getMessage());
            Sentry.captureException(e);
            e.printStackTrace();
            return java.util.List.of();
        }
    }
}
