package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuentesNotFound;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRefrescoService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

@Service
public class RefrescoService implements IRefrescoService {
    private final IFuenteRepository fuenteRepository;
    private final IHechoRepository hechoRepository;

    public RefrescoService(IHechoRepository hechoRepository,
                           IFuenteRepository fuenteRepository) {
        this.hechoRepository = hechoRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    public Mono<Void> refreshAllHechos() {
        return this.fuenteRepository.findAll()
                .switchIfEmpty(Mono.error(new FuentesNotFound()))
                .flatMapMany(Flux::fromIterable)
                .filter(f -> !f.getTipoFuente().equals(OrigenHecho.DINAMICA))
                .flatMap(f -> Flux.fromIterable(f.getHechos()))
                .flatMap(this.hechoRepository::saveHecho)
                .then();
    }
}
