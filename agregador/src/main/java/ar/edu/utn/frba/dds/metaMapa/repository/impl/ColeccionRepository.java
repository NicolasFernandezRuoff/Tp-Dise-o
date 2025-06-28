package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioDePertenencia;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.ObjetoNoNuloException;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class ColeccionRepository implements IColeccionRepository {
    private Map<String, Coleccion> colecciones = new HashMap<>(); // Diccionario de colecciones con UUID
    private Map<FuenteKey, List<Hecho>> hechosPorFuente = new HashMap<>(); // Diccionario de hechos por fuenteId y origen
    private final IHechoRepository hechoRepository;

    public ColeccionRepository(IHechoRepository hechoRepository) {
        this.hechoRepository = hechoRepository;
        try {
            // CriterioDePertenencia criterio = new CriterioTitulo("Caída de aeronave impacta en Olavarría"); // Acepta cualquier hecho
            CriterioDePertenencia criterio = hecho -> true;
            Coleccion coleccionEjemplo = new Coleccion("Colección de Prueba", criterio); // Usa constructor simplificado
            coleccionEjemplo.setId("550e8400-e29b-41d4-a716-446655440000"); // UUID hardcodeado para ejemplo
            coleccionEjemplo.agregarFuente(new FuenteKey(OrigenHecho.ESTATICA, 1L));
            coleccionEjemplo.agregarFuente(new FuenteKey(OrigenHecho.DINAMICA, 1L));

            this.add(coleccionEjemplo);
        } catch (ObjetoNoNuloException e) {
            throw new RuntimeException("Error al crear colección hardcodeada", e);
        }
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
        String id = UUID.randomUUID().toString();
        coleccion.setId(id);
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
    public Mono<Coleccion> findById(String id) {
        Coleccion coleccionBuscada = colecciones.get(id);
        return Mono.justOrEmpty(coleccionBuscada);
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