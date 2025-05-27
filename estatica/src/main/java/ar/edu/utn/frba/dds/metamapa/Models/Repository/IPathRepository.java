package ar.edu.utn.frba.dds.metaMapa.models.repository;

import java.util.List;

public interface IPathRepository {
    void guardarDiccionarioPath(Long id, String path);
    List<Long> todosLosPaths();
    String idPorPath(Long idFuente);
    boolean tienePathLaFuente(Long idFuente);
}
