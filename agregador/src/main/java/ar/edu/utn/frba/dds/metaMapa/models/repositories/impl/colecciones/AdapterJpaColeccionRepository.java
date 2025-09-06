package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IColeccionRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public class AdapterJpaColeccionRepository implements IColeccionRepository {
    private final JpaColeccionRepository jpaColeccionRepository;

    public AdapterJpaColeccionRepository(JpaColeccionRepository jpaColeccionRepository) {
        this.jpaColeccionRepository = jpaColeccionRepository;
    }

    @Override
    public Mono<Coleccion> findById(Long id) {
        return null;
    }

    @Override
    public Mono<List<Fuente>> getFuentesById(Long id) {
        return null;
    }

    @Override
    public Mono<Coleccion> save(Coleccion coleccion) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Flux<Coleccion> findAll() {
        return null;
    }
}
