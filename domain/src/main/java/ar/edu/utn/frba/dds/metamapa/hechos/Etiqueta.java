package ar.edu.utn.frba.dds.metamapa.hechos;

import ar.edu.utn.frba.dds.metamapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metamapa.validadores.Validador;
import lombok.Getter;


@Getter
public class Etiqueta {
    private final String nombreDeEtiqueta;

    public Etiqueta(String nombreDeEtiqueta) throws ObjetoNoNuloException {
        Validador.esNoNulo(Etiqueta.class, nombreDeEtiqueta);
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }
}
