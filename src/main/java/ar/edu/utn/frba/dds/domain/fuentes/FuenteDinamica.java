package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

import java.util.ArrayList;
import java.util.List;

public class FuenteDinamica implements Fuente {
    private List<Hecho> hechos; //todo esto no va

    public FuenteDinamica(Hecho hecho1) {
        hechos = new ArrayList<>();
    }
    @Override
    public List<Hecho> obtenerHechos() {
        return List.of();
    }
    public void agregarHecho(Hecho hecho) {
        hechos.add(hecho);
    }
}
