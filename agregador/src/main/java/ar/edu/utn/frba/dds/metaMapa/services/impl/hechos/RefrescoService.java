package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuentesNotFound;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.ColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRefrescoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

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
        logger.info("Refrescando...");

        // System.out.println("Refrescando las fuentes: " + fuenteRepository.findAll());

        // fuenteRepository.findAll()
        // .collectList() // convertir a lista para poder imprimir
        // .doOnNext(lista -> System.out.println("Fuentes en repo antes del refresh: " + lista))
        // .block(); // bloquear para debugging, solo en tests o dev

        return fuenteRepository.findAll()
                //.doOnNext(lista -> System.out.println("Fuentes en repo antes del refresh: " + lista))
                .flatMapMany(Flux::fromIterable) // convertimos la lista a un flujo de fuentes
                //.doOnNext(f -> System.out.println("Fuente encontrada: " + f.getId() + ", tipo: " + f.getTipoFuente()))
                .filter(f -> !f.getTipoFuente().equals(OrigenHecho.DINAMICA))
                //.doOnNext(f -> System.out.println("Fuente filtrada (no dinámica): " + f.getId()))
                .flatMap(f -> Flux.fromIterable(f.getHechos())
                        //.doOnNext(h -> System.out.println("Hecho obtenido de la fuente " + f.getId() + ": " + h))
                        .collectList()
                        .flatMap(hechoDTOs -> {
                        //System.out.println("Guardando hechos de la fuente " + f.getId() + ": " + hechoDTOs.size());
                        return hechoService.saveAll(hechoDTOs).then(Mono.just(f));
                        })
                )
                .flatMap(fuenteRepository::save)
//                .doOnNext(f -> System.out.println("Fuente: " + f.getId() + " con hechos ACA EN REFRESCANDO: " + f.getHechos()))
//                .doOnNext(f -> System.out.println("Fuente actualizada con lastUpdate: " + f.getLastUpdate()))
                .then();
    }
}
