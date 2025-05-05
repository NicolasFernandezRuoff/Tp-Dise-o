package ar.edu.utn.frba.dds.domain.hechos;

import ar.edu.utn.frba.dds.domain.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.domain.validadores.Validador;

import java.util.Objects;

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
