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
    private final IFuenteRepository fuenteRepository;
    private final IHechoService hechoService;
    private static final Logger logger = LoggerFactory.getLogger(RefrescoService.class);

    public RefrescoService(IHechoService hechoService,
                           IFuenteRepository fuenteRepository) {
        this.hechoService = hechoService;
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    public Mono<Void> refreshAllHechos() {
        logger.info("[Agregacion.RefrescoService] Refrescando...");

        // 4. Ahora que los hechos se guardaron, guardamos/actualizamos la fuente
        return fuenteRepository.findAll()
                .flatMapMany(Flux::fromIterable) // Asumo que findAll devuelve Mono<List<Fuente>>
                .flatMap(f -> {
                    logger.info("[Agregacion.RefrescoService] Refrescando hechos de la Fuente con ID: {}", f.getId());
                    return Flux.fromIterable(f.getHechos())
                            .collectList() // 2. Juntamos los hechos en una lista
                            .flatMap(hechoDTOs -> {
                                System.out.println(hechoDTOs);

                                return hechoService.saveAll(hechoDTOs)
                                        .then(Mono.just(f));
                            });
                })
                .flatMap(fuenteRepository::save)
                .doOnNext(c -> logger.info("[Agregacion.RefrescoService] Fuente actualizada"))
                .then();
    }
}
