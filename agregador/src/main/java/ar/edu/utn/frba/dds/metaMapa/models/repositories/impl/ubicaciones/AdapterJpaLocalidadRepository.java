package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("dev")
public class AdapterJpaLocalidadRepository implements ILocalidadRepository {
    private final JpaLocalidadRepository jpaLocalidadRepository;

    public AdapterJpaLocalidadRepository(JpaLocalidadRepository jpaLocalidadRepository) {
        this.jpaLocalidadRepository = jpaLocalidadRepository;
    }

    public Flux<Localidad> saveAll(List<Localidad> localidades) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.saveAll(localidades))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    public Flux<Localidad> findAll() {
        return Mono.fromCallable(this.jpaLocalidadRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }


    public Flux<Localidad> findAllWithoutDesconocido(Specification<Localidad> spec) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.findAll(spec))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    public Mono<Localidad> findByNombre(String nombre) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.findByNombre(nombre)).subscribeOn(Schedulers.boundedElastic()).map(Optional::get);
    }

    public Mono<Localidad> findByNombreAndMunicipio(String nombre, Municipio municipio) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.findByNombreAndMunicipio(nombre, municipio).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Localidad> save(Localidad localidad) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.save(localidad))
                .subscribeOn(Schedulers.boundedElastic());
    }
}