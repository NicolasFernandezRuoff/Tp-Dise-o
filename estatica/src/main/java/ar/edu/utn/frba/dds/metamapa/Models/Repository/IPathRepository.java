package ar.edu.utn.frba.dds.metaMapa.models.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface IPathRepository {
    void guardarDiccionarioPath(Integer id, String path);
    List<Integer> todosLosPaths();
    String idPorPath(Integer idFuente);
    boolean tienePathLaFuente(Integer idFuente);
}
