package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Coleccion;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.hechos.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class ColeccionRepository implements IColeccionRepository {
    private Map<Long, Coleccion> colecciones = new HashMap<>(); // Diccionario de colecciones
    private Map<FuenteKey, List<Hecho>> hechosPorFuente = new HashMap<>(); // Diccionario de hechos por fuenteId y origen
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final IHechoRepository hechoRepository;

    public ColeccionRepository(IHechoRepository hechoRepository) {
        this.hechoRepository = hechoRepository;
    }

    @Override
    public Mono<List<Hecho>> obtenerHechosPorColeccion(Long coleccionId) {
        Coleccion coleccionConsulta = colecciones.get(coleccionId);
        if (coleccionConsulta == null) {
            return Mono.empty(); // ToDo: exception de notFound
        }
        // ToDo: exception para fuentekey no encontrada
        List<FuenteKey> fuenteKeys = coleccionConsulta.getFuentesKeys();
        List<Hecho> hechosDeFuentes = fuenteKeys.stream()
                .map(hechosPorFuente::get)                        // obtenemos List<Hecho> por cada FuenteKey
                .filter(Objects::nonNull)                         // evitamos posibles null si alguna clave no está presente
                .flatMap(List::stream)
                .filter(coleccionConsulta::hechoCumpleCriterio)   // convertimos cada lista en un stream de Hecho
                .collect(Collectors.toList());
        return Mono.just(hechosDeFuentes);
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

}
