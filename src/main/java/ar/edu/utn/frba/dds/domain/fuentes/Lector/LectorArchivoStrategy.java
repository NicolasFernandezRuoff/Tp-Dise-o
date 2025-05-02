package ar.edu.utn.frba.dds.domain.fuentes.Lector;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface LectorArchivoStrategy {
    public abstract List<Hecho> leerArchivo(String path);
}

// Consideramos la posibilidad de que se quiera cambiar la lectura a otro tipo de archivos
// tanto en ejecución como no, por eso la interfaz y también el Strategy