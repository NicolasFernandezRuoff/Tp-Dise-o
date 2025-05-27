package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.criterioDePertenencia.CriterioTitulo;
import ar.edu.utn.frba.dds.metaMapa.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.hechos.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.personas.Administrador;
import ar.edu.utn.frba.dds.metaMapa.criterioDePertenencia.CriterioDePertenencia;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.exceptions.ObjetoNoNuloException;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ColeccionRepository implements IColeccionRepository {
    private Map<Long, Coleccion> colecciones = new HashMap<>(); // Diccionario de colecciones
    private Map<FuenteKey, List<Hecho>> hechosPorFuente = new HashMap<>(); // Diccionario de hechos por fuenteId y origen
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final IHechoRepository hechoRepository;

    public ColeccionRepository(IHechoRepository hechoRepository) {
        this.hechoRepository = hechoRepository;
        try {
            CriterioDePertenencia criterio = new CriterioTitulo("Caída de aeronave impacta en Olavarría"); // Acepta cualquier hecho

            Coleccion coleccionEjemplo = new Coleccion("Colección de Prueba", criterio);
            coleccionEjemplo.agregarFuente(new FuenteKey(OrigenHecho.ESTATICA, 3L));
            coleccionEjemplo.agregarFuente(new FuenteKey(OrigenHecho.PROXY, 1L));

            this.add(coleccionEjemplo);
        } catch (ObjetoNoNuloException e) {
            throw new RuntimeException("Error al crear colección hardcodeada", e);
        }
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
