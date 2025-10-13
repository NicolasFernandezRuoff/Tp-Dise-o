package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public interface LectorArchivoStrategy {
    List<Hecho> leerArchivo(String path, Long idFuente);
}
