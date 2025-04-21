package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FuenteDinamica extends Fuente {
    private List<Hecho> hechos; //todo esto no va a ir en un futuro

    public FuenteDinamica() {
        hechos = new ArrayList<>();
    }

    @Override
    public List<Hecho> obtenerHechos() {
        return hechos.stream().filter(hecho -> !hechosEliminados.contains(hecho.getTitulo())).collect(Collectors.toList());
    }
    public void agregarHecho(Hecho hecho) {
        hechos.add(hecho);
    }


}
