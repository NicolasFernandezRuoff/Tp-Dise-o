package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.FuenteEstatica;

import java.util.List;

public interface IPathRepository {
    void guardarDiccionarioPath(Long id, FuenteEstatica fuente);
    List<Long> todosLosPaths();
    String idPorPath(Long idFuente);
    boolean tienePathLaFuente(Long idFuente);
}
