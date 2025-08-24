package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

import java.util.List;

public interface IColeccionRepository {
    Mono<Coleccion> findById(String id);
    Mono<List<Fuente>> getFuentesById(String id);
    Mono<Coleccion> save(Coleccion coleccion);
    Mono<Coleccion> update(Coleccion coleccion);
    Mono<Void> delete(String id);
    Flux<Coleccion> findAll();
    //Mono<List<HechoDTO>> getAllHechosByCollection(String id);
}
