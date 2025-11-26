package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

@Repository
@Profile("dev")
public class AdapterJpaCategoriaRepository implements ICategoriaRepository {
    private final JpaCategoriaRepository jpaCategoriaRepository;

    public AdapterJpaCategoriaRepository(JpaCategoriaRepository jpaCategoriaRepository) {
        this.jpaCategoriaRepository = jpaCategoriaRepository;
    }

    @Override
    public Flux<Categoria> findAll() {
        return Mono.fromCallable(jpaCategoriaRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }


    @Override
    public Mono<Categoria> findById(Long id) {
        return Mono.fromCallable(() -> this.jpaCategoriaRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Categoria> findByDescripcion(String descripcion) {
        return Mono.fromCallable(() -> this.jpaCategoriaRepository.findFirstByDescripcion(descripcion).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Optional<Categoria> findByDescripcionOptional(String descripcion){
        return this.jpaCategoriaRepository.findFirstByDescripcion(descripcion);
    }

    @Override
    public Mono<Categoria> save(Categoria categoria) {
        return Mono.fromCallable(() -> this.jpaCategoriaRepository.save(categoria))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<Categoria> saveAll(List<Categoria> categorias) {
        return Mono.fromCallable(() -> this.jpaCategoriaRepository.saveAll(categorias))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return Mono.fromRunnable(() -> this.jpaCategoriaRepository.deleteById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    @Override
    public Flux<Categoria> findAllByDescripcionIn(List<String> descripciones) {
        return Mono.fromCallable(() -> this.jpaCategoriaRepository.findAllByDescripcionIn(descripciones))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    public Mono<Void> deleteAll() {
        return Mono.fromRunnable(jpaCategoriaRepository::deleteAll)
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    public Flux<Categoria> findByCreatedAtAfter(LocalDateTime createdAt) {
        return Mono.fromCallable(() -> this.jpaCategoriaRepository.findAllByCreatedAtAfter(createdAt))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
}
