package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.data.jpa.domain.Specification;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoRepository {

    Mono<Hecho> saveHecho(Hecho hecho);
    Mono<Void> delete(Long id);
    Mono<Void> setEliminadoTrue(Long id);
    Mono<List<Hecho>> findAll(Specification<Hecho> specs);
    Mono<Hecho> findById(Long id);
    Mono<List<Hecho>> findByFuente_Id(Long idFuenteInterna);
    Flux<Hecho> saveAll(List<Hecho> hechos);
    ;
}
