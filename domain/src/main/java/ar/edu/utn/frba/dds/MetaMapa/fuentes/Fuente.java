package ar.edu.utn.frba.dds.MetaMapa.fuentes;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;

import java.util.List;

public interface Fuente {
    public void cargarHechos();
    public List<Hecho> obtenerHechos();
}