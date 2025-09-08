package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class Coleccion {
    private final Long id;
    private final List<Fuente> fuentes;

    public Coleccion(Long id, List<Fuente> fuentes) {
        this.id = id;
        this.fuentes = fuentes;
    }
}
