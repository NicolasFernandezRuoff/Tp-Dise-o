package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Coleccion;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAgregacionRepository {

//    Mono<List<Coleccion>> findAllCollections();
    Mono<Hecho> save(Hecho hecho);
//    Mono<Hecho> delete(Hecho hecho);
//    Mono<Hecho> findHechoBy(Long id);
//    Mono<List<Hecho>> findAll(Long idFuente);
//    Mono<Coleccion> findById(Long id);
}
