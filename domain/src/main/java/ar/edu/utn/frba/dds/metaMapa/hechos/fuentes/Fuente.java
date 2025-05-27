package ar.edu.utn.frba.dds.metaMapa.hechos.fuentes;

import ar.edu.utn.frba.dds.metaMapa.hechos.Hecho;

import java.util.List;

public interface Fuente {
    void cargarHechos();
    List<Hecho> obtenerHechos();
    Long getId();
}