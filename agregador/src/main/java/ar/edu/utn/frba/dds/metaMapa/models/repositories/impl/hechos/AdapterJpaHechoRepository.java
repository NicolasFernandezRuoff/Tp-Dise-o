package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Repository
@Profile("jpa")
public class AdapterJpaHechoRepository implements IHechoRepository {
    private final JpaHechoRepository jpaHechoRepository;

    public AdapterJpaHechoRepository(final JpaHechoRepository jpaHechoRepository) {
        this.jpaHechoRepository = jpaHechoRepository;
    }

    @Override
    public Mono<Hecho> saveHecho(Hecho hecho) {
        return Mono.fromCallable(() -> jpaHechoRepository.save(hecho))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Void> delete(Long id) {
        return Mono.fromRunnable(() -> jpaHechoRepository.deleteById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    @Override
    public Mono<List<Hecho>> findAll() {
        return Mono.fromCallable(jpaHechoRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Hecho> findById(Long id) {
        return Mono.fromCallable(() -> jpaHechoRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Hecho> findByTitle(String titulo) {
        return Mono.fromCallable(() -> jpaHechoRepository.findByTitulo(titulo).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<List<Hecho>> findHechosByFuente(Long idFuente, OrigenHecho origen) {
        return Mono.fromCallable(() -> jpaHechoRepository.findHechosByFuenteAndOrigen(idFuente, origen))
                .subscribeOn(Schedulers.boundedElastic());
    }
}