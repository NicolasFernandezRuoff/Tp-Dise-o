package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.ubicacion;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Provincia {
    private final Long id;
    private final String nombre;
    public Provincia(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
}
