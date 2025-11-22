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
        return fuenteRepository.findAll()
                .flatMapMany(Flux::fromIterable) // convertimos la lista a un flujo de fuentes
                .filter(f -> !f.getTipoFuente().equals(OrigenHecho.DINAMICA))
                .flatMap(f -> Flux.fromIterable(f.getHechos())
                        .collectList()
                        .flatMap(hechoDTOs -> {
                            int cantHechos = hechoDTOs.size();
                            return hechoService.saveAll(hechoDTOs)
                                    .doOnNext(nn -> logger.info("Hechos refrescados: {}", cantHechos))
                                    .then(Mono.just(f));
                        })
                )
                .flatMap(f -> {
                    try {
                        return Flux.fromIterable(f.getHechos())
                                .collectList()
                                .flatMap(hechoDTOs -> {
                                    if (hechoDTOs.isEmpty()) {
                                        return Mono.just(f);
                                    }
                                    return hechoService.saveAll(hechoDTOs)
                                            .then(Mono.just(f));
                                })
                                .onErrorResume(error -> {
                                    logger.error("Error al refrescar hechos de la fuente ID={}, tipo={}: {}",
                                            f.getId(), f.getTipoFuente(), error.getMessage());
                                    return Mono.just(f); // Continuar con otras fuentes
                                });
                    } catch (Exception e) {
                        logger.error("Error al obtener hechos de la fuente ID={}, tipo={}: {}",
                                f.getId(), f.getTipoFuente(), e.getMessage());
                        return Mono.just(f); // Continuar con otras fuentes
                    }
                })
                .flatMap(fuenteRepository::save)
                .doOnNext(f -> logger.info("Actualización último refresco de la fuente: {}", f.getId()))
                .onErrorResume(error -> {
                    logger.error("Error al guardar fuente durante el refresco: {}", error.getMessage());
                    return Mono.empty(); // Continuar con otras fuentes
                })
                .then();
    }
}
