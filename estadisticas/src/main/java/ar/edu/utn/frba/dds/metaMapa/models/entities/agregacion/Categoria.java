package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Categoria {
    private final Long id;
    private final String nombre;

    public Categoria(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

}
