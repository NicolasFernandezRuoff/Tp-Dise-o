package ar.edu.utn.frba.dds.metaMapa.schedulers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.services.SchedulerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class EstadisticasScheduler {
    private final SchedulerService schedulerService;
    private static final Logger logger = LoggerFactory.getLogger(EstadisticasScheduler.class);

    public EstadisticasScheduler(SchedulerService schedulerService) {
        this.schedulerService = schedulerService;
    }

    // @Scheduled(cron = "0 0 6 1 * ?")
    @Scheduled(fixedRate = 10000)
    public void ejecutarEstadisticas() {
        logger.info("Procesando estadisticas...");
        this.limpliarVistas();
        schedulerService.procesarEstadisticas();
    }

    @CacheEvict(value = "hechosPorProvinciaYCategoria", allEntries = true)
    public void limpliarVistas() {
        System.out.println("Limpiando estadisticas...");
    }
}
