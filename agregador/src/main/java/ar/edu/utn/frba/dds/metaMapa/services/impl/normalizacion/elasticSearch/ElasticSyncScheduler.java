package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ElasticSyncScheduler {
    private final CategorySearchService categorySearchService;
    private static final Logger logger = LoggerFactory.getLogger(ElasticSyncScheduler.class);

    public ElasticSyncScheduler(CategorySearchService categorySearchService) {
        this.categorySearchService = categorySearchService;
    }

    // @Scheduled(cron = "0 0 4 */1 * *")
    // @Scheduled(fixedRate = 30000) // Desactivado temporalmente por error de conexión a Elasticsearch
    public Mono<Void> elasticSync() {
        logger.info("ElasticSyncScheduler iniciado");
        return this.categorySearchService.syncCategories();
    }
}
