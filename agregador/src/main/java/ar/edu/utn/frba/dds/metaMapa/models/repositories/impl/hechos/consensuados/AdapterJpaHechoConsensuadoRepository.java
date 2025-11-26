package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.consensuados;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Repository
@Profile("dev")
public class AdapterJpaHechoConsensuadoRepository implements IHechoConsensuadoRepository {
    private final JpaHechoConsensuadoRepository jpaHechoConsensuadoRepository;

    public AdapterJpaHechoConsensuadoRepository(JpaHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.jpaHechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    @Override
    public Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado) {
        return Mono.fromCallable(() -> this.jpaHechoConsensuadoRepository.save(hechoConsensuado))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<Long> findAllIdsByColeccion_Id(Long idColeccion) {
        return Mono.fromCallable(() -> this.jpaHechoConsensuadoRepository
                .findAllIdsByColeccion_Id(idColeccion))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<HechoConsensuado> saveAll(List<HechoConsensuado> hechosConsensuados) {
        return Mono.fromCallable(() -> this.jpaHechoConsensuadoRepository.saveAll(hechosConsensuados))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

   @Override
    public Mono<Void> deleteAllByColeccion_Id(Long idColeccion) {
        return Mono.fromRunnable(() -> jpaHechoConsensuadoRepository.deleteAllByColeccion_Id(idColeccion))
               .then();
    }
}
