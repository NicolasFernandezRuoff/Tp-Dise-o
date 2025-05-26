package ar.edu.utn.frba.dds.metamapa.hechos;

import ar.edu.utn.frba.dds.metamapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metamapa.validadores.Validador;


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
