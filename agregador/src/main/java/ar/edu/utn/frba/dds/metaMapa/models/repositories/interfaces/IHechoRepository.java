package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoRepository {

    Mono<Hecho> saveHecho(Hecho hecho);
    Mono<Void> delete(Long id);
    Mono<Void> setEliminadoTrue(Long id);
    // Paginado
    Flux<Hecho> findAll(Specification<Hecho> specs, int page, int size);

    // No paginado (SOBRECARGA)
    Flux<Hecho> findAll(Specification<Hecho> specs);

    Mono<Hecho> findById(Long id);
    Flux<Hecho> saveAll(List<Hecho> hechos);
    Flux<Hecho> findAll();
    Mono<Hecho> findByFuenteAndIdPorFuente(Fuente fuente, Long idPorFuente);

    Mono<Page<Hecho>> findAllPaged(Specification<Hecho> specs, Pageable pageable);
}
