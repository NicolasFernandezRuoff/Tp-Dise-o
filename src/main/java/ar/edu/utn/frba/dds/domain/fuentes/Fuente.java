package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class Fuente {
    protected List<Hecho> hechos;

    public void cargarHechos() { }

    public List<Hecho> obtenerHechos() {
        return hechos.stream().filter(hecho -> !hecho.isEliminado()).toList();
    }
}