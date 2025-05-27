package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;

import java.util.List;

public interface LectorArchivoStrategy {
    List<HechoDTO> leerArchivo(String path, Long idFuente);
}

// Consideramos la posibilidad de que se quiera cambiar la lectura a otro tipo de archivos
// tanto en ejecución como no, por eso la interfaz y también el Strategy