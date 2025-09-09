package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class Coleccion {
    private final Long id;
    private final String titulo;

    public Coleccion(Long id, String titulo) {
        this.id = id;
        this.titulo = titulo;
    }
}
