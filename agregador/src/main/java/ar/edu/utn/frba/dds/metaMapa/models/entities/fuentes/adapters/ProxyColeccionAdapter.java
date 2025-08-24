package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public interface ProxyColeccionAdapter {
    List<Coleccion> getColecciones();
    List<Hecho> getHechosByColeccion(Coleccion coleccion);
}
