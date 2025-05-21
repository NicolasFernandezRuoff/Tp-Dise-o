package ar.edu.utn.frba.dds.MetaMapa.hechos;

import lombok.Setter;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
import lombok.Getter;


@Getter
public class Etiqueta {
    private final String nombreDeEtiqueta;

    public Etiqueta(String nombreDeEtiqueta) throws ObjetoNoNuloException {
        Validador.esNoNulo(Etiqueta.class, nombreDeEtiqueta);
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }
}
