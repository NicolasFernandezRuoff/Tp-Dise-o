package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;


@Profile("memory")
public class CategoriaRepository implements ICategoriaRepository {
    private Map<Long, Categoria> categorias = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);


    @Override
    public Mono<List<Categoria>> findAll() {
        return Mono.just(categorias.values().stream().collect(Collectors.toList()));
    }

    @Override
    public Mono<Categoria> findById(Long id) {
        return Mono.just(categorias.get(id));
    }

    @Override
    public Mono<Categoria> save(Categoria categoria) {
        if (categoria.getId() == null) {
            categoria.setId(idGenerator.getAndIncrement()); // asignar id nuevo
        }
        categorias.put(categoria.getId(), categoria);
        return Mono.just(categoria);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        categorias.remove(id);
        return Mono.empty();
    }



    @Override
    public Mono<Categoria> findByDescripcion(String descripcion) {
        return null; //todo
    }

    @Override
    public Optional<Categoria> findByDescripcionOptional(String descripcion) {
        return Optional.empty();
    }

    @Override
    public Flux<Categoria> saveAll(List<Categoria> categorias) {
        return null;
    }

    @Override
    public Mono<Void> deleteAll() {
        return null;
    }

    @Override
    public Mono<List<Categoria>> findAllByDescripcionIn(List<String> descripciones) { return null; }
}
