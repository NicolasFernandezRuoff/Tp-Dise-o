package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRefrescoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class RefrescoService implements IRefrescoService {
    private static final int BATCH_SIZE = 200;          // probar 100-500
    private static final int CONCURRENCY = 32;          // número paralelo para flatMap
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
                // procesar fuentes en paralelo pero evitando inundar
                .flatMap(fuente ->
                                // transformamos en FLUX de hechos reactivo sin bloquear
                                fuente.getHechosReactive()
                                        // agrupar en batches para guardar en bloques
                                        .buffer(BATCH_SIZE)
                                        .filter(batch -> !batch.isEmpty())
                                        .flatMap(batch -> {
                                            // saveAll debe aceptar un batch (Flux/Iterable)
                                            return hechoService.saveAll(batch)
                                                    .collectList() // guardado por batch
                                                    .doOnNext(saved -> logger.info("[Agregación.RefrescoService] Guardados {} hechos para fuente {}", saved.size(), fuente.getId()));
                                        }, CONCURRENCY)
                        , CONCURRENCY
                )
                .doOnError(e -> logger.error("[Agregación.RefrescoService] Error refrescando: {}", e.getMessage()))
                .then()
                .doOnSuccess(v -> logger.info("[Agregación.RefrescoService] Refresco terminado"));
    }
}

