package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioDePertenencia;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.ObjetoNoNuloException;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ColeccionRepository implements IColeccionRepository {
    private Map<Long, Coleccion> colecciones = new HashMap<>(); // Diccionario de colecciones
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final IHechoRepository hechoRepository;

    public ColeccionRepository(IHechoRepository hechoRepository) {
        this.hechoRepository = hechoRepository;
    }

    public Mono<Coleccion> save(Coleccion coleccion) {
        Long id = idGenerator.getAndIncrement();
        colecciones.put(id, coleccion);
        return Mono.just(coleccion);
    }

    @Override
    public Mono<Coleccion> findById(Long id) {
        Coleccion coleccionBuscada = colecciones.get(id);
        return Mono.justOrEmpty(coleccionBuscada);
    }

    @Override
    public Mono<List<Fuente>> getFuentesById(Long id) {
        Coleccion colec = colecciones.get(id);
        return Mono.just(colec.getFuentes());
    }
}