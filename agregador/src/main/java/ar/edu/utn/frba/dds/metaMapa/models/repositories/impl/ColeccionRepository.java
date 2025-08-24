package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

import java.util.*;

@Repository
public class ColeccionRepository implements IColeccionRepository {
    private Map<String, Coleccion> colecciones = new HashMap<>(); // Diccionario de colecciones

    public ColeccionRepository() {}

    @Override
    public Mono<Coleccion> findById(String id) {
        Coleccion coleccionBuscada = colecciones.get(id);
        return Mono.justOrEmpty(coleccionBuscada);
    }

    @Override
    public Mono<List<Fuente>> getFuentesById(String id) {
        Coleccion colec = colecciones.get(id);
        return Mono.just(colec.getFuentes());
    }

    @Override
    public Mono<Coleccion> save(Coleccion coleccion) {
        if (coleccion.getId() == null) {
            String id = UUID.randomUUID().toString();
            coleccion.setId(id);
        }
        colecciones.put(coleccion.getId(), coleccion);
        return Mono.just(coleccion);
    }

    @Override
    public Mono<Coleccion> update(Coleccion coleccion) {
        if (coleccion.getId() == null) {
            return Mono.error(new IllegalArgumentException("El ID de la colección es requerido para actualizar"));
        }
        colecciones.put(coleccion.getId(), coleccion);
        return Mono.just(coleccion);
    }

    @Override
    public Mono<Void> delete(String id) {
        colecciones.remove(id);
        return Mono.empty();
    }

    @Override
    public Flux<Coleccion> findAll() {
        return Flux.fromIterable(colecciones.values());
    }

}