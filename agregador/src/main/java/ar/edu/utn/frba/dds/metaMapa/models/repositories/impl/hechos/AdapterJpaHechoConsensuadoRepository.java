package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import reactor.core.publisher.Mono;

import java.util.List;

public class AdapterJpaHechoConsensuadoRepository implements IHechoConsensuadoRepository {
    private final JpaHechoConsensuadoRepository jpaHechoConsensuadoRepository;

    public AdapterJpaHechoConsensuadoRepository(JpaHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.jpaHechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    @Override
    public Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado) {
        return null;
    }

    @Override
    public Mono<List<HechoConsensuado>> findByColeccion(Long coleccion) {
        return null;
    }
}
