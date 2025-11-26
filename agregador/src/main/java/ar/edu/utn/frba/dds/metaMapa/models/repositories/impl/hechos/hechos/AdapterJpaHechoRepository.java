package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Repository
@Profile("dev")
public class AdapterJpaHechoRepository implements IHechoRepository {
    private final JpaHechoRepository jpaHechoRepository;

    public AdapterJpaHechoRepository(JpaHechoRepository jpaHechoRepository) {
        this.jpaHechoRepository = jpaHechoRepository;
    }

    @Override
    public Mono<Hecho> saveHecho(Hecho hecho) {
        return Mono.fromCallable(() -> jpaHechoRepository.save(hecho))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Flux<Hecho> saveAll(List<Hecho> hechos) {
        return Mono.fromCallable(() -> jpaHechoRepository.saveAll(hechos))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Void> setEliminadoTrue(Long id) {
        return Mono.fromRunnable(() -> jpaHechoRepository.setEliminadoTrue(id))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    @Override
    public Flux<Hecho> findAll(Specification<Hecho> specs, int page, int size) {
        return Mono.fromCallable(() ->
                        jpaHechoRepository.findAll(specs, PageRequest.of(page, size)).getContent()
                ).subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<Hecho> findAll(Specification<Hecho> specs) {
        return Mono.fromCallable(() ->
                        jpaHechoRepository.findAll(specs)
                )
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    public Flux<Hecho> findAll() {
        return Mono.fromCallable(jpaHechoRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Hecho> findById(Long id) {
        System.out.println(id);
        return Mono.fromCallable(() -> jpaHechoRepository.findById(id).orElse(null))
                .doOnNext(h -> System.out.println("Hecho repositeado: " + h.getId()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Hecho> findByFuenteAndIdPorFuente(Fuente fuente, Long idPorFuente) {
        return Mono.fromCallable(() -> jpaHechoRepository.findByFuenteAndIdPorFuente(fuente, idPorFuente).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Page<Hecho>> findAllPaged(Specification<Hecho> specs, Pageable page) {
        return Mono.fromCallable(() -> this.jpaHechoRepository.findAll(specs, page))
                .subscribeOn(Schedulers.boundedElastic());
    }
}