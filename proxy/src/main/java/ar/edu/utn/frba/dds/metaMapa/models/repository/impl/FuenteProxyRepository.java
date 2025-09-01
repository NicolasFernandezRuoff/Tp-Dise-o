package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.fuente.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IFuenteProxyRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Repository
public class FuenteProxyRepository implements IFuenteProxyRepository {
    private final Map<Long, Fuente> diccionarioFuentes = new HashMap<>();

    @Override
    public void agregarFuente(Long id, Fuente fuente) {
        this.diccionarioFuentes.put(id, fuente);
    }

    @Override
    public Mono<Fuente> obtenerFuentePorId(Long id) {
        Fuente fuente = this.diccionarioFuentes.get(id);
        if (fuente == null) {
            System.out.println("Fuente no encontrada con id: " + id);
        }
        // Devuelve Mono.empty() si no hay fuente
        return Mono.justOrEmpty(fuente);
    }
    @Override
    public Boolean existeFuenteCon(Long id) {
        return this.diccionarioFuentes.containsKey(id);
    }
}