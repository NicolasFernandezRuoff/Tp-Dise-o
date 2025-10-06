package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import ar.edu.utn.frba.dds.metaMapa.schedulers.ConsensoScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ElasticSyncScheduler {
    private final ElasticSyncService elasticSyncService;
    private static final Logger logger = LoggerFactory.getLogger(ElasticSyncScheduler.class);

    public ElasticSyncScheduler(ElasticSyncService elasticSyncService) {
        this.elasticSyncService = elasticSyncService;
    }

    // @Scheduled(cron = "0 0 4 */1 * *")
    @Scheduled(fixedRate = 30000)
    public Mono<Void> elasticSync() {
        logger.info("ElasticSyncScheduler iniciado");
        return this.elasticSyncService.syncCategories();
    }
}
