package ar.edu.utn.frba.dds.metaMapa.hechos;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;

public class Categoria {
    private final String descripcion;

    @JsonCreator
    public Categoria(@JsonProperty("descripcion") String descripcion) {
        this.descripcion = descripcion;
    }
    public String getDescripcion() {
        return descripcion;
    }

}
