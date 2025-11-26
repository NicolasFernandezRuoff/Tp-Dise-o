package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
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
    public Flux<Provincia> findAll(Specification<Provincia> provSpecs) {
        return Mono.fromCallable(() ->this.provinciaRepository.findAll(provSpecs))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Provincia> findByNombre(String nombre) {
        return Mono.fromCallable(() ->
                        // AQUÍ ESTABA EL ERROR: Debes llamar a findFirstByNombre
                        this.provinciaRepository.findFirstByNombre(nombre).orElse(null)
                )
                .subscribeOn(Schedulers.boundedElastic())
                // Protección contra nulos
                .flatMap(p -> p != null ? Mono.just(p) : Mono.empty());
    }

    @Override
    public Mono<Provincia> save(Provincia provincia) {
        return Mono.fromCallable(() -> this.provinciaRepository.save(provincia))
                .subscribeOn(Schedulers.boundedElastic());
    }
}