package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IApiHechoRepository;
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
    private final Map<Integer, List<HechoOutputDTO>> diccionarioDeFuentes = new HashMap<>();
    //           diccionario<ClaveFuente(Solo APIs), List<HechoOutputDTO>>


    @Override
    public Mono<Void> actualizarHechos(Integer idFuente, List<HechoOutputDTO> hechosActuales){
        diccionarioDeFuentes.put(idFuente, hechosActuales);
        return Mono.empty();
    }

    @Override
    public Mono<Void> guardarHechos(Integer idFuente, List<HechoOutputDTO> nuevosHechos) {
        diccionarioDeFuentes.merge(idFuente, nuevosHechos, (hechosViejos, hechosNuevos) -> {
            List<HechoOutputDTO> combinados = new ArrayList<>(hechosViejos);
            combinados.addAll(hechosNuevos);
            return combinados;
        });
        return Mono.empty();
    }

    @Override
    public Flux<HechoOutputDTO> getTodosLosHechos(LocalDateTime updatedAt) {
        List<HechoOutputDTO> todosLosHechos = diccionarioDeFuentes.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        return Flux.fromIterable(filtrarPorFecha(todosLosHechos, updatedAt));
    }

    @Override
    public boolean existeHechoCargado(Integer idFuente, Integer pageSize){
        return diccionarioDeFuentes.containsKey(idFuente) // Si existe la fuente
                 || pageSize == null;
        //          si quiere todas las paginas
    }

    @Override
    public Flux<HechoOutputDTO> obtenerHechosDeUnaPagina(Integer idFuente, Integer pagina, Integer pageSize, LocalDateTime updatedAt) {
        if (!diccionarioDeFuentes.containsKey(idFuente)) return Flux.empty(); // Medio que no hace falta porque ya paso la verificacion del principio pero por las dudas
        List<HechoOutputDTO> hechos = this.filtrarPorFecha(diccionarioDeFuentes.get(idFuente), updatedAt); // Pido los hechos por id de fuente
        if (pageSize == null) {
            return Flux.fromIterable(hechos);
        }

        int tamañoRealDiccionario = Math.min(hechos.size(), pageSize); // Por si el pageSize es mas grande que el tamaño del diccionario
        int desde = (pagina - 1) * tamañoRealDiccionario;
        int hasta = Math.min(desde + tamañoRealDiccionario, hechos.size());

        return Flux.fromIterable(hechos.subList(desde, hasta));

    }

    private  List<HechoOutputDTO> filtrarPorFecha(List<HechoOutputDTO> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdatedAt().isAfter(updatedAt)).toList();
    }


    @Override
    public Mono<HechoOutputDTO> eliminarPor(Integer idFuente, Integer idHecho) {
        return this.obtenerHechoPor(idFuente, idHecho); // Busco el hecho por una id;
    }

    @Override
    public Mono<HechoOutputDTO> obtenerHechoPor(Integer idFuente, Integer idHecho) {
        HechoOutputDTO hecho = diccionarioDeFuentes.get(idFuente).get(idHecho - 1);
        if (diccionarioDeFuentes.containsKey(idFuente) && hecho != null) {
            return Mono.just(hecho);
        }
        return Mono.empty();
    }



}
