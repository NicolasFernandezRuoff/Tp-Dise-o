package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionRepository {
    Mono<Coleccion> findById(Long id);
    Mono<List<Fuente>> getFuentesById(Long id);
    Mono<Coleccion> save(Coleccion coleccion);
    Mono<Void> delete(Long id);
    Flux<Coleccion> findAll();
    Mono<Coleccion> findByIdWithCriterios(Long id);
    Mono<Long> contarHechosDe(Long id);

    Mono<String> buscarPrimeraFotoAsociadaAunHecho(Long id, Pageable pag);
}
