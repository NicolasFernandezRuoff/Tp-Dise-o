package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.repository.IPathRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class PathRepository implements IPathRepository {
    private final Map<Integer, String> diccionarioPaths = new HashMap<>();

    @Override
    public boolean tienePathLaFuente(Integer idFuente){
        return this.diccionarioPaths.containsKey(idFuente);
    }

    @Override
    public void guardarDiccionarioPath(Integer id, String path){
        diccionarioPaths.put(id, path);
    }

    @Override
    public List<Integer> todosLosPaths() {
        return new ArrayList<>(diccionarioPaths.keySet());
    }

    @Override
    public String idPorPath(Integer idFuente){
        return diccionarioPaths.get(idFuente);
    }
}
