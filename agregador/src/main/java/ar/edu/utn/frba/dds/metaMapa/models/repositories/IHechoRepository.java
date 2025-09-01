package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoRepository {

    Mono<Hecho> saveHecho(Hecho hecho);
    Mono<Void> delete(Long id);
    Mono<Hecho> findByHechoKey(HechoHashCode hechoKey);
    Mono<List<Hecho>> findAll();
    Mono<Hecho> findById(Long id);
    Mono<Hecho> findByTitle(String titulo);
    Mono<List<Hecho>> findHechosByFuente(Long idFuente, OrigenHecho origen);

}
