package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.fuentes;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;
import lombok.Getter;

import java.util.List;

@Getter
public abstract class Fuente {
    protected List<Hecho> hechos;

    public void cargarHechos() { }

    public List<Hecho> obtenerHechos() {
        return hechos.stream().filter(hecho -> !hecho.isEliminado()).toList();
    }
}