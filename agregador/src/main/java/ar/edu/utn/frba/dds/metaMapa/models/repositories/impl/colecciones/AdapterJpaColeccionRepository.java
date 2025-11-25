package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Repository
@Profile("dev")
public class AdapterJpaColeccionRepository implements IColeccionRepository {
    private final JpaColeccionRepository jpaColeccionRepository;

    public AdapterJpaColeccionRepository(JpaColeccionRepository jpaColeccionRepository) {
        this.jpaColeccionRepository = jpaColeccionRepository;
    }

    @Override
    public Mono<Coleccion> findById(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Coleccion> findByIdWithCriterios(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findByIdWithCriterios(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<List<Fuente>> getFuentesById(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findFuentesByColeccionId(id))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Coleccion> save(Coleccion coleccion) {
        return Mono.fromCallable(() -> jpaColeccionRepository.save(coleccion))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Void> delete(Long id) {
        return Mono.fromRunnable(() -> jpaColeccionRepository.deleteById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    // Se usa defer() ya que es LAZY y nos da un verdadero comportamiento reactivo,
    // asegurando que la operación bloqueante (findAll) se ejecute solo al suscribirse
    // y en el hilo designado (boundedElastic), mientras que si usamos el flux directo
    // la operación se ejecutaría inmediatamente en el hilo llamador, bloqueándolo
    @Override
    public Flux<Coleccion> findAll() {
        return Flux.defer(() -> Flux.fromIterable(jpaColeccionRepository.findAll()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Long> contarHechosDe(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.countHechosByColeccionId(id))
                .subscribeOn(Schedulers.boundedElastic());
    }


    @Override
    public Mono<String> buscarPrimeraFotoAsociadaAunHecho(Long id, Pageable pag) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findPrimeraFotoDeColeccion(id, pag))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(lista -> {
                    if (lista.isEmpty()) {
                        return Mono.empty();
                    }

                    return Mono.just(lista.get(0));
                });
    }
}



