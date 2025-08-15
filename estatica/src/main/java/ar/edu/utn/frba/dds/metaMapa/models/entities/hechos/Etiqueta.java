package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public class Etiqueta {
    private final String nombreDeEtiqueta;

    @JsonCreator
    public Etiqueta(String nombreDeEtiqueta) {
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }

    @JsonValue
    public String getNombreDeEtiqueta() {
        return nombreDeEtiqueta;
    }

}
