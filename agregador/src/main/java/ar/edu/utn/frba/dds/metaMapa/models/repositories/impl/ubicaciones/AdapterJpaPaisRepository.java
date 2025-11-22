package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Repository
@Profile("dev")
public class AdapterJpaPaisRepository implements IPaisRepository {
    private final JpaPaisRepository jpaPaisRepository;

    public AdapterJpaPaisRepository(JpaPaisRepository jpaPaisRepository) {
        this.jpaPaisRepository = jpaPaisRepository;
    }

    public Mono<Pais> save(Pais pais) {
        return Mono.fromCallable(() -> jpaPaisRepository.save(pais))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Pais> findById(Long id) {
        return Mono.fromCallable( () -> jpaPaisRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Pais> findByNombre(String nombre) {
        return Mono.fromCallable( () -> jpaPaisRepository.findByNombre(nombre).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

}
