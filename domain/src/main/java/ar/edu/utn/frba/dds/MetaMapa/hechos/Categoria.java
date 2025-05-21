package ar.edu.utn.frba.dds.MetaMapa.hechos;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
import lombok.Getter;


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
