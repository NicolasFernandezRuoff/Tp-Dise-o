package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuentesNotFound;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRefrescoService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
                .doOnNext(fuentes -> {
                    System.out.println("Fuentes encontradas: " + fuentes.size());
                    fuentes.forEach(fuente ->
                            System.out.println("Fuente: " + fuente.getId() + " - " + fuente.getTipoFuente())
                    );
                })
                .switchIfEmpty(Mono.error(new FuentesNotFound()))
                .flatMapMany(Flux::fromIterable)
                .filter(f -> !f.getTipoFuente().equals(OrigenHecho.DINAMICA))
                .doOnNext(fuenteFiltrada ->
                        System.out.println("Fuente después de filtrar DINAMICA: " + fuenteFiltrada.getId() + " - " + fuenteFiltrada.getTipoFuente())
                )
                .flatMap(f -> Flux.fromIterable(f.getHechos()))
                .doOnNext(hecho ->
                        System.out.println("Procesando hecho: " + hecho.getId())
                )
                .flatMap(this.hechoRepository::saveHecho)
                .doOnNext(hechoGuardado ->
                        System.out.println("Hecho guardado: " + hechoGuardado.getId())
                )
                .then();
    }
}
