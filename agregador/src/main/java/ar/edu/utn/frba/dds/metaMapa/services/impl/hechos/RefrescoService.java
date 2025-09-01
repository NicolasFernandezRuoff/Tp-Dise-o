package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRefrescoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class RefrescoService implements IRefrescoService {
    private final IFuenteService fuenteService;
    private final IHechoRepository hechoRepository;

    public RefrescoService(IHechoRepository hechoRepository,
                           IFuenteService fuenteService) {
        this.hechoRepository = hechoRepository;
        this.fuenteService = fuenteService;
    }

    @Override
    public Mono<Void> refreshAllHechos() {
        return this.fuenteService.findAllFuentes()
                .flatMapMany(Flux::fromIterable)
                .filter(f -> !f.getTipoFuente().equals(OrigenHecho.DINAMICA))
                .doOnNext(f -> System.out.println("AA: " + f.getBaseUrl()))
                .flatMap(f -> Flux.fromIterable(f.getHechos()))
                .flatMap(this.hechoRepository::saveHecho)
                .then();
    }
}
