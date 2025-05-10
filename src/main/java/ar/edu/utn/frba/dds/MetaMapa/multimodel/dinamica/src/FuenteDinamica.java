package ar.edu.utn.frba.dds.MetaMapa.multimodel.dinamica.src;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.fuentes.Fuente;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;
import lombok.Getter;

import java.util.ArrayList;

// Probablemente la borremos por YAGNI
@Getter
public class FuenteDinamica extends Fuente {

    public FuenteDinamica() {
        hechos = new ArrayList<>();
    }

    public void agregarHecho(Hecho hecho) {
        hechos.add(hecho);
    }


}
