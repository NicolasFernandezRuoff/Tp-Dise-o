package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ICategoriaRepository {
    Mono<List<Categoria>> findAll();
    Mono<Categoria> findById(Long id);
    Mono<Categoria> save(Categoria categoria);
    Mono<Void> deleteById(Long id);
    Mono<Categoria> findByDescripcion(String descripcion);
    Mono<List<Categoria>> findAllByDescripcionIn(List<String> descripciones);
    Flux<Categoria> saveAll(List<Categoria> categorias);
    Mono<Void> deleteAll();
}
