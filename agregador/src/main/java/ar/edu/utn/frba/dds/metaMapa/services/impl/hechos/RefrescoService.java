package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRefrescoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class RefrescoService implements IRefrescoService {
    private static final int BATCH_SIZE = 500;          // Aumentar para mejor performance
    private static final int CONCURRENCY_FUENTES = 4;   // Reducir concurrencia de fuentes
    private static final int CONCURRENCY_BATCHES = 4;  // Concurrencia para batches

    private final IFuenteRepository fuenteRepository;
    private final IHechoService hechoService;
    private static final Logger logger = LoggerFactory.getLogger(RefrescoService.class);

    public RefrescoService(IHechoService hechoService, IFuenteRepository fuenteRepository) {
        this.hechoService = hechoService;
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    public Mono<Void> refreshAllHechos() {
        logger.info("[Agregación.RefrescoService] Inicio de refresco");

        return fuenteRepository.findAll()
                // Procesar fuentes en paralelo con backpressure
                .flatMap(fuente ->
                                procesarFuente(fuente)
                                        .onErrorResume(error -> {
                                            logger.error("[Agregación.RefrescoService] Error procesando fuente {}: {}",
                                                    fuente.getId(), error.getMessage());
                                            return Mono.empty(); // Continuar con otras fuentes
                                        }),
                        CONCURRENCY_FUENTES
                )
                .then()
                .doOnSuccess(v -> logger.info("[Agregación.RefrescoService] Refresco terminado exitosamente"))
                .doOnError(e -> logger.error("[Agregación.RefrescoService] Error general en refresco: {}", e.getMessage()));
    }

    private Mono<Void> procesarFuente(Fuente fuente) {
        logger.debug("[Agregación.RefrescoService] Procesando fuente: {}", fuente.getId());

        return fuente.getHechosReactive()
                .buffer(BATCH_SIZE)
                .filter(batch -> !batch.isEmpty())
                .flatMap(batch -> this.hechoService.saveAll(batch)
                                .onErrorResume(error -> {
                                    logger.warn("[Agregación.RefrescoService] Error en batch de fuente {}, continuando: {}",
                                            fuente.getId(), error.getMessage());
                                    return Flux.empty();
                                }),
                        CONCURRENCY_BATCHES
                )
                .then();
    }

}