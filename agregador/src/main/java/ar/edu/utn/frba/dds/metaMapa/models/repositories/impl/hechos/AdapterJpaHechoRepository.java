package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import reactor.core.publisher.Mono;

import java.util.List;

public class AdapterJpaHechoRepository implements IHechoRepository {
    private final JpaHechoRepository jpaHechoRepository;

    public AdapterJpaHechoRepository(final JpaHechoRepository jpaHechoRepository) {
        this.jpaHechoRepository = jpaHechoRepository;
    }


    @Override
    public Mono<Hecho> saveHecho(Hecho hecho) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<Hecho> findByHechoKey(HechoHashCode hechoKey) {
        return null;
    }

    @Override
    public Mono<List<Hecho>> findAll() {
        return null;
    }

    @Override
    public Mono<Hecho> findById(Long id) {
        return null;
    }

    @Override
    public Mono<Hecho> findByTitle(String titulo) {
        return null;
    }

    @Override
    public Mono<List<Hecho>> findHechosByFuente(Long idFuente, OrigenHecho origen) {
        return null;
    }
}
