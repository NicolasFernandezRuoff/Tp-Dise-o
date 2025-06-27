package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Coleccion;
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

    @Override
    public Mono<List<Hecho>> findHechosByFuenteKeys(List<FuenteKey> fuenteKeys) {
        List<Hecho> hechosDeFuentes = fuenteKeys.stream()
                .map(hechosPorFuente::get)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .collect(Collectors.toList());

        return Mono.justOrEmpty(hechosDeFuentes);
    }

    public void add(Coleccion coleccion) {
        Long id = idGenerator.getAndIncrement();
        colecciones.put(id, coleccion);
    }

    @Override
    public Mono<Hecho> save(Hecho hecho) {
        FuenteKey fuenteKey = new FuenteKey(hecho.getOrigen(), hecho.getIdFuente());
        List<Hecho> hechos = hechosPorFuente.computeIfAbsent(fuenteKey, k -> new ArrayList<>());
        hechos.add(hecho);
        return this.hechoRepository.save(hecho); // Guardamos paralelamente en hechoRepository
    }

    @Override
    public Mono<Coleccion> findById(Long id) {
        Coleccion coleccionBuscada = colecciones.get(id);
        return Mono.justOrEmpty(coleccionBuscada);
    }
}