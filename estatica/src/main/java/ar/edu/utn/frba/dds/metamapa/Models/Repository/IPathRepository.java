package ar.edu.utn.frba.dds.metamapa.Models.Repository;

import java.util.List;

public interface IPathRepository {
    void guardarDiccionarioPath(Integer id, String path);
    List<Integer> todosLosPaths();
    String idPorPath(Integer idFuente);
    boolean tienePathLaFuente(Integer idFuente);
}
