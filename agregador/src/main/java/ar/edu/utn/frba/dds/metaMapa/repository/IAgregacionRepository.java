package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAgregacionRepository {

    Mono<Hecho> save(Hecho hecho);
    Mono<List<Hecho>> findByFuenteKeys(List<FuenteKey> fuentesKeys);
    Mono<Coleccion> findColeccionById(Long id);
    Mono<List<Hecho>> findAll();
    //    Mono<List<Coleccion>> findAllCollections();
    //    Mono<Hecho> delete(Hecho hecho);
    //    Mono<Hecho> findHechoBy(Long id);
    //    Mono<List<Hecho>> findAll(Long idFuente);
    //    Mono<Coleccion> findById(Long id);
}
