package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Coleccion;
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
