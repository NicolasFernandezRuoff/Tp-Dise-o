package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoRepository {

    Mono<Hecho> saveHecho(Hecho hecho);
    Mono<Void> delete(HechoHashCode hechoKey);
    Mono<Hecho> findByHechoKey(HechoHashCode hechoKey);
    Mono<List<Hecho>> findAll();
    Mono<Hecho> findByTitle(String titulo);
    Mono<List<Hecho>> findHechosByFuente(Long id, OrigenHecho o);
}
