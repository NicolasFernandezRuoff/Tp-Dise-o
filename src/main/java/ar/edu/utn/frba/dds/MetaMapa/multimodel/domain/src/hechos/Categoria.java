package hechos;

import exceptions.ObjetoNoNuloException;
import lombok.Getter;
import validadores.Validador;

@Getter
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
