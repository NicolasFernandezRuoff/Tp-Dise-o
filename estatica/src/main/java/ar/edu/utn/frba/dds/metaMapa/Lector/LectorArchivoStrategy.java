package ar.edu.utn.frba.dds.metaMapa.Lector;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;

import java.util.List;

public interface LectorArchivoStrategy {
    public abstract List<Hecho> leerArchivo(String path);
}

// Consideramos la posibilidad de que se quiera cambiar la lectura a otro tipo de archivos
// tanto en ejecución como no, por eso la interfaz y también el Strategy