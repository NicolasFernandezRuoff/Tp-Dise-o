package ar.edu.utn.frba.dds.MetaMapa.fuentes;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;

import java.util.Collection;
import java.util.List;

public interface Fuente {
    List<Hecho> obtenerHechos();
}//TODO, la cree para que colleccion no joda, hay que unificar todo cuando mergeemos