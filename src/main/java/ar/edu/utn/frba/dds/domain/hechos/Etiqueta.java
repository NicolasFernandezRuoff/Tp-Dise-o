package ar.edu.utn.frba.dds.domain.hechos;

import lombok.Getter;

import java.util.Objects;

@Getter
public class Etiqueta {
    private String nombreDeEtiqueta;

    public Etiqueta(String nombreDeEtiqueta) {
        if (Objects.isNull(nombreDeEtiqueta)) {
            throw new IllegalArgumentException("El nombreDeEtiqueta es obligatorio.");
        }
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }
}
