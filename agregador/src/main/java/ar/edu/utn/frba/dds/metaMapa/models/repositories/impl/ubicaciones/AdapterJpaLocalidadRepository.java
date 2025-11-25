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

    @Override
    public Flux<Localidad> findAll(Specification<Localidad> localidadSpecs) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.findAll(localidadSpecs))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    public Mono<Localidad> findByNombreAndMunicipio(String nombre, Municipio municipio) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.findFirstByNombreAndMunicipio(nombre, municipio).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Localidad> save(Localidad localidad) {
        return Mono.fromCallable(() -> this.jpaLocalidadRepository.save(localidad))
                .subscribeOn(Schedulers.boundedElastic());
    }
}