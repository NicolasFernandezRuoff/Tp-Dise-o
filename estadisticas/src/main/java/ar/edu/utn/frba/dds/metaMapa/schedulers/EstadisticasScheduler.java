package ar.edu.utn.frba.dds.metaMapa.schedulers;

import ar.edu.utn.frba.dds.metaMapa.services.impl.SchedulerService;
import io.sentry.Sentry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EstadisticasScheduler {
    private final SchedulerService schedulerService;
    private static final Logger logger = LoggerFactory.getLogger(EstadisticasScheduler.class);

    public EstadisticasScheduler(SchedulerService schedulerService) {
        this.schedulerService = schedulerService;
    }

    // @Scheduled(cron = "0 0 6 1 * ?")
    @Scheduled(fixedRate = 20000)
    public void ejecutarEstadisticas() {
        logger.info("[Estadisticas.EstadisticasScheduler] Procesando estadisticas...");
        this.limpliarVistas();
        try {
            schedulerService.procesarEstadisticas();
        } catch (Exception e) {
            Sentry.captureException(e);
            logger.error("[Estadisticas.EstadisticasScheduler] Error al procesar estadísticas. El servicio del agregador puede no estar disponible: {}", e.getMessage());
            logger.debug("[Estadisticas.EstadisticasScheduler] Stack trace completo:", e);
        }
    }

    @CacheEvict(value = "hechosPorProvinciaYCategoria", allEntries = true)
    public void limpliarVistas() {
        logger.info("[Estadisticas.EstadisticasScheduler] Limpiando estadisticas en caché...");
    }
}
