package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collection;
import java.util.List;

@Repository
@Profile("dev")
public class AdapterJpaFuenteRepository implements IFuenteRepository {
    private final JpaFuenteRepository jpaFuenteRepository;

    public AdapterJpaFuenteRepository(final JpaFuenteRepository jpaFuenteRepository) {
        this.jpaFuenteRepository = jpaFuenteRepository;
    }

    @Override
    public Mono<Fuente> save(Fuente fuente) {
        return Mono.fromCallable(() -> jpaFuenteRepository.save(fuente))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<Fuente> findAll() {
        return Flux.defer(() -> Flux.fromIterable(jpaFuenteRepository.findAll()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Fuente> findById(Long id) {
        return Mono.fromCallable(() -> jpaFuenteRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Fuente> findByTipoOrigenAndIdFuenteExterna(OrigenHecho tipo, Long id) {
        return Mono.fromCallable(() -> jpaFuenteRepository.findByTipoFuenteAndIdFuenteExterna(tipo, id)
                        .orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<Fuente> findAllByIdFuenteExternaIn(Collection<Long> ids, OrigenHecho tipoOrigen) {
        return Flux.defer(() -> Flux.fromIterable(jpaFuenteRepository.findAllByIdFuenteExternaIn(ids, tipoOrigen)))
                .subscribeOn(Schedulers.boundedElastic()); // evita bloquear hilo de EventLoop
    }
}
