package ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface LectorArchivoStrategy {
    public List<HechoOutputDTO> leerArchivo(String path, Integer idFuente);
}

// Consideramos la posibilidad de que se quiera cambiar la lectura a otro tipo de archivos
// tanto en ejecución como no, por eso la interfaz y también el Strategy