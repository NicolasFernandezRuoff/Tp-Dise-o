package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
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
    private final Map<Long, List<HechoDTO>> diccionarioDeFuentes = new HashMap<>();
    //           diccionario<ClaveFuente(Solo APIs), List<HechoOutputDTO>>


    @Override
    public Mono<Void> actualizarHechos(Long idFuente, List<HechoDTO> hechosActuales){
        diccionarioDeFuentes.put(idFuente, hechosActuales);
        return Mono.empty();
    }

    @Override
    public Mono<Void> guardarHechos(Long idFuente, List<HechoDTO> nuevosHechos) {
        diccionarioDeFuentes.merge(idFuente, nuevosHechos, (hechosViejos, hechosNuevos) -> {
            List<HechoDTO> combinados = new ArrayList<>(hechosViejos);
            combinados.addAll(hechosNuevos);
            return combinados;
        });
        return Mono.empty();
    }

    @Override
    public Flux<HechoDTO> getTodosLosHechos(LocalDateTime updatedAt) {
        List<HechoDTO> todosLosHechos = diccionarioDeFuentes.values().stream()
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
    public Flux<HechoDTO> obtenerHechosDeUnaPagina(Long idFuente, Integer pagina, Integer pageSize, LocalDateTime updatedAt) {
        if (!diccionarioDeFuentes.containsKey(idFuente)) return Flux.empty(); // Medio que no hace falta porque ya paso la verificacion del principio pero por las dudas
        List<HechoDTO> hechos = this.filtrarPorFecha(diccionarioDeFuentes.get(idFuente), updatedAt); // Pido los hechos por id de fuente
        if (pageSize == null) {
            return Flux.fromIterable(hechos);
        }

        int tamañoRealDiccionario = Math.min(hechos.size(), pageSize); // Por si el pageSize es mas grande que el tamaño del diccionario
        int desde = (pagina - 1) * tamañoRealDiccionario;
        int hasta = Math.min(desde + tamañoRealDiccionario, hechos.size());

        return Flux.fromIterable(hechos.subList(desde, hasta));

    }

    private  List<HechoDTO> filtrarPorFecha(List<HechoDTO> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }


    @Override
    public Mono<HechoDTO> eliminarPor(Long idFuente, Long idHecho) {
        return this.obtenerHechoPor(idFuente, idHecho); // Busco el hecho por una id;
    }

    @Override
    public Mono<HechoDTO> obtenerHechoPor(Long idFuente, Long idHecho) {
        HechoDTO hecho = diccionarioDeFuentes.get(idFuente).get((int) (idHecho - 1));
        if (diccionarioDeFuentes.containsKey(idFuente) && hecho != null) {
            return Mono.just(hecho);
        }
        return Mono.empty();
    }
}
