package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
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
public class AdapterJpaMunicipioRepository implements IMunicipioRepository {
    public JpaMunicipioRepository jpaMunicipioRepository;

    public AdapterJpaMunicipioRepository(JpaMunicipioRepository jpaMunicipioRepository) {
        this.jpaMunicipioRepository = jpaMunicipioRepository;
    }

    @Override
    public Flux<Municipio> saveAll(List<Municipio> municipios) {
        return Mono.fromCallable(() -> this.jpaMunicipioRepository.saveAll(municipios))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<Municipio> findAll() {
        return Mono.fromCallable(this.jpaMunicipioRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<Municipio> findAllWithoutDesconocido(Specification<Municipio> spec) {
        return Mono.fromCallable(() -> this.jpaMunicipioRepository.findAll(spec))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Municipio> findByNombre(String nombre){
        return Mono.fromCallable(() -> this.jpaMunicipioRepository.findByNombre(nombre)).subscribeOn(Schedulers.boundedElastic()).flatMap(Mono::justOrEmpty);
    }

    @Override
    public Mono<Municipio> findByNombreAndProvincia(String nombre, Provincia provincia) {
        return Mono.fromCallable(() -> this.jpaMunicipioRepository.findByNombreAndProvincia(nombre, provincia).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Municipio> save(Municipio municipio){
        return Mono.fromCallable(() -> this.jpaMunicipioRepository.save(municipio))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(Mono::justOrEmpty);
    }

    @Override
    public Flux<Municipio> findAllByNombreAndProvincia (String nombre, Provincia provincia) {
        return Mono.fromCallable(() -> this.jpaMunicipioRepository.findAllByNombreAndProvincia(nombre, provincia))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
}