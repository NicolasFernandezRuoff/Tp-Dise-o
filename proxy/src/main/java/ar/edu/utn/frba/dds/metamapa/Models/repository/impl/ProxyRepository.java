package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.repository.IProxyRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ProxyRepository implements IProxyRepository {
    private final Map<Integer, String> diccionarioFuentesPath = new HashMap<>();

    @Override
    public Mono<Void> guardarPath(Integer idFuente, String path) {
        diccionarioFuentesPath.put(idFuente, path);
        return Mono.empty();
    }

    @Override
    public boolean existeUnPath(Integer idFuente){
        return diccionarioFuentesPath.containsKey(idFuente);
    }

    @Override
    public String pathdPor(Integer idFuente){
        return diccionarioFuentesPath.get(idFuente);
    }

    @Override
    public List<Integer> obtenerIdFuentes(){
        return new ArrayList<>(diccionarioFuentesPath.keySet());
    }
}