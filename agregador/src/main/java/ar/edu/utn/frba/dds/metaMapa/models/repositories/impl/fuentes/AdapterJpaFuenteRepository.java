package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import reactor.core.publisher.Mono;

import java.util.List;

public class AdapterJpaFuenteRepository implements IFuenteRepository {
    private final JpaFuenteRepository jpaFuenteRepository;

    public AdapterJpaFuenteRepository(final JpaFuenteRepository jpaFuenteRepository) {
        this.jpaFuenteRepository = jpaFuenteRepository;
    }

    @Override
    public Mono<Fuente> save(Fuente fuente) {
        return null;
    }

    @Override
    public Mono<Fuente> findByFuenteHashCode(FuenteHashCode f) {
        return null;
    }

    @Override
    public Mono<List<Fuente>> findAll() {
        return null;
    }

    @Override
    public Mono<Fuente> findById(Long id) {
        return null;
    }

    @Override
    public Mono<Long> getLastIdEstatica() {
        return null;
    }
}
