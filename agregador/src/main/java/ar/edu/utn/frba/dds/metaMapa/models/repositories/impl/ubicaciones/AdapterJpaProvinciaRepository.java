package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("dev")
public class AdapterJpaProvinciaRepository implements IProvinciaRepository {
    public final JpaProvinciaRepository provinciaRepository;

    public AdapterJpaProvinciaRepository(JpaProvinciaRepository provinciaRepository) {
        this.provinciaRepository = provinciaRepository;
    }

    public Flux<Provincia> saveAll(List<Provincia> provincias) {
        return Mono.fromCallable(() -> this.provinciaRepository.saveAll(provincias))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<Provincia> findAll() {
        return Mono.fromCallable(this.provinciaRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    public Mono<Provincia> findByNombre(String nombre) {
        return Mono.fromCallable(() -> this.provinciaRepository.findByNombre(nombre))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(Mono::justOrEmpty);
    }

    @Override
    public Mono<Provincia> save(Provincia provincia) {
        return Mono.fromCallable(() -> this.provinciaRepository.save(provincia))
                .subscribeOn(Schedulers.boundedElastic());
    }
}