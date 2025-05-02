package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Probablemente la borremos por YAGNI
public class FuenteDinamica extends Fuente {

    public FuenteDinamica() {
        hechos = new ArrayList<>();
    }

    public void agregarHecho(Hecho hecho) {
        hechos.add(hecho);
    }


}
