package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Repository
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
    public Mono<List<Fuente>> findAll() {
        return Mono.fromCallable(() -> jpaFuenteRepository.findAll())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Fuente> findById(Long id) {
        return Mono.fromCallable(() -> jpaFuenteRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

}
