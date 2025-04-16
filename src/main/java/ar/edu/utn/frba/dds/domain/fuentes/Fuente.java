package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

import java.util.List;

public interface Fuente {
    public List<Hecho> obtenerHechos();
}