package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.validadores.Validador;


public class Categoria {
    private final String descripcion;

    public Categoria(String descripcion) throws ObjetoNoNuloException {
        Validador.esNoNulo(Categoria.class, descripcion);
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

}
