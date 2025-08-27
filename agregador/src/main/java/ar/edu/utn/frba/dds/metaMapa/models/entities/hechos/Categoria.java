package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

public class Categoria {

    @Getter
    private final String descripcion;

    @JsonCreator
    public Categoria(String descripcion) {
        this.descripcion = descripcion;
    }

    @JsonValue
    public String getDescripcion() {
        return descripcion;
    }

}
