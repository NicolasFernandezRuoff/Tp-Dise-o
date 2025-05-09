package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.validadores.Validador;
import lombok.Getter;

@Getter
public class Etiqueta {
    private final String nombreDeEtiqueta;

    public Etiqueta(String nombreDeEtiqueta) throws ObjetoNoNuloException {
        Validador.esNoNulo(Etiqueta.class, nombreDeEtiqueta);
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }
}
