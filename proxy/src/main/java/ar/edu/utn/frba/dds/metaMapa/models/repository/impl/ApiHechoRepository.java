package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;


import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.ErrorHandler;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IApiHechoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class ApiHechoRepository implements IApiHechoRepository {
    private final Map<Long, List<Hecho>> diccionarioDeFuentes = new HashMap<>();
    private static final Logger log = LoggerFactory.getLogger(ApiHechoRepository.class.getName());
    //           diccionario<ClaveFuente(Solo APIs), List<HechoOutputDTO>>


    @Override
    public Mono<Void> actualizarHechos(Long idFuente, List<Hecho> hechosActuales){
        diccionarioDeFuentes.put(idFuente, hechosActuales);
        return Mono.empty();
    }

    @Override
    public Mono<Void> guardarHechos(Long idFuente, List<Hecho> nuevosHechos) {
        log.info("[Proxy.ApiHechoRepository] Guardando {} Hechos de la Fuente con ID: {}", nuevosHechos.size(), idFuente);
        diccionarioDeFuentes.merge(idFuente, nuevosHechos, (hechosViejos, hechosNuevos) -> {
            List<Hecho> combinados = new ArrayList<>(hechosViejos);
            combinados.addAll(hechosNuevos);
            return combinados;
        });
        return Mono.empty();
    }

    @Override
    public Flux<Hecho> obtenerHechos(LocalDateTime updatedAt) {
        List<Hecho> todosLosHechos = diccionarioDeFuentes.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        return Flux.fromIterable(filtrarPorFecha(todosLosHechos, updatedAt));
    }

    @Override
    public boolean existeHechoCargado(Long idFuente, Integer pageSize){
        return diccionarioDeFuentes.containsKey(idFuente) // Si existe la fuente
                 || pageSize == null;
        //          si quiere todas las paginas
    }

    @Override
    public Flux<Hecho> obtenerHechosDeUnaPagina(Long idFuente, Integer pagina, Integer pageSize, LocalDateTime updatedAt) {
        if (!diccionarioDeFuentes.containsKey(idFuente)) return Flux.empty(); // Medio que no hace falta porque ya paso la verificacion del principio pero por las dudas
        List<Hecho> hechos = this.filtrarPorFecha(diccionarioDeFuentes.get(idFuente), updatedAt); // Pido los hechos por id de fuente
        if (pageSize == null) {
            return Flux.fromIterable(hechos);
        }

        int tamañoRealDiccionario = Math.min(hechos.size(), pageSize); // Por si el pageSize es mas grande que el tamaño del diccionario
        int desde = (pagina - 1) * tamañoRealDiccionario;
        int hasta = Math.min(desde + tamañoRealDiccionario, hechos.size());

        return Flux.fromIterable(hechos.subList(desde, hasta));
    }

    private  List<Hecho> filtrarPorFecha(List<Hecho> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }


    @Override
    public Mono<Hecho> eliminarPor(Long idFuente, Long idHecho) {
        log.info("[Proxy.ApiHechoRepository] Eliminando hecho con la Fuente {} y el ID {}", idFuente, idHecho);
        return this.obtenerHechoPor(idFuente, idHecho); // Busco el hecho por una id;
    }

    @Override
    public Mono<Hecho> obtenerHechoPor(Long idFuente, Long idHecho) {
        List<Hecho> hechos = diccionarioDeFuentes.get(idFuente);

        if (hechos == null) {
            return Mono.empty();
        }

        return hechos.stream()
                .filter(h -> h.getId().equals(idHecho))
                .findFirst()
                .map(Mono::just)
                .orElse(Mono.empty()); // o .orElse(Mono.error(new NotFoundException("Hecho no encontrado")));
    }

}
