package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.FuenteEstatica;

import java.util.List;

public interface IPathRepository {
    void guardarDiccionarioPath(FuenteEstatica fuente);
    List<FuenteEstatica> todasLasFuentes();
    String idPorPath(Long idFuente);
    boolean tienePathLaFuente(Long idFuente);
    FuenteEstatica getFuente(Long idFuete);
}
