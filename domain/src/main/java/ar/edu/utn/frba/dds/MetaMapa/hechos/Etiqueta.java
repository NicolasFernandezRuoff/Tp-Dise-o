package hechos;

import lombok.Setter;
import exceptions.ObjetoNoNuloException;
import validadores.Validador;
import lombok.Getter;


@Getter
public class Etiqueta {
    private final String nombreDeEtiqueta;

    public Etiqueta(String nombreDeEtiqueta) throws ObjetoNoNuloException {
        Validador.esNoNulo(Etiqueta.class, nombreDeEtiqueta);
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }
}
