package ar.edu.utn.frba.dds.domain.hechos;

import ar.edu.utn.frba.dds.domain.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.domain.validadores.Validador;
import lombok.Getter;

import java.util.Objects;

@Getter
public class Etiqueta {
    private final String nombreDeEtiqueta;

    public Etiqueta(String nombreDeEtiqueta) throws ObjetoNoNuloException {
        Validador.esNoNulo(Etiqueta.class, nombreDeEtiqueta);
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }
}
