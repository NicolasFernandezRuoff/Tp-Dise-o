package ar.edu.utn.frba.dds.metaMapa.models.repository;

import java.util.List;

public interface IPathRepository {
    void guardarDiccionarioPath(Integer id, String path);
    List<Integer> todosLosPaths();
    String idPorPath(Integer idFuente);
    boolean tienePathLaFuente(Integer idFuente);
}
