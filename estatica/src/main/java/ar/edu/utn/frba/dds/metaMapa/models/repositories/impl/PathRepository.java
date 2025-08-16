package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;


import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.FuenteEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IPathRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class PathRepository implements IPathRepository {
    private final Map<Long, FuenteEstatica> diccionarioPaths = new HashMap<>();

    @Override
    public boolean tienePathLaFuente(Long idFuente){
        return this.diccionarioPaths.containsKey(idFuente);
    }

    @Override
    public void guardarDiccionarioPath(Long id, FuenteEstatica fuente){
        diccionarioPaths.put(id, fuente);
    }

    @Override
    public List<Long> todosLosPaths() {
        return new ArrayList<>(diccionarioPaths.keySet());
    }

    @Override
    public String idPorPath(Long idFuente){
        return diccionarioPaths.get(idFuente).getPath();
    }
}
