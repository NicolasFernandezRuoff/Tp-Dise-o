package ar.edu.utn.frba.dds.MetaMapa.hechos.fuentes;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;

import java.util.List;

public interface Fuente {
    void cargarHechos();
    List<Hecho> obtenerHechos();
    Long getId();
}