package ar.edu.utn.frba.dds.domain.hechos;

import java.util.Objects;

public class Categoria {
    private final String descripcion;

    public Categoria(String descripcion) {
        if(Objects.isNull(descripcion))
            throw new IllegalArgumentException("Entrada de dato inválida");
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

}
