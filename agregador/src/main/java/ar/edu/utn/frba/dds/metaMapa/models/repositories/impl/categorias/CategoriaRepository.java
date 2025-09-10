package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@Profile("memory")
public class CategoriaRepository implements ICategoriaRepository {

    @Override
    public Mono<List<Categoria>> findAll() {
        return null;
    }

    @Override
    public Mono<Categoria> findById(Long id) {
        return null;
    }

    @Override
    public Mono<Categoria> save(Categoria categoria) {
        return null;
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return null;
    }

    @Override
    public Mono<Categoria> findByDescripcion(String descripcion) {
        return null;
    }

    @Override
    public Flux<Categoria> saveAll(List<Categoria> categorias) {
        return null;
    }

    @Override
    public Mono<List<Categoria>> findAllByDescripcionIn(List<String> descripciones) { return null; }
}
