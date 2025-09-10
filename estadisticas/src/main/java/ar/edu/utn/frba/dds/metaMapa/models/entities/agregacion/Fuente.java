package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import jakarta.persistence.Id;
import lombok.Getter;

// Se modela únicamente con el objetivo de servir como unión de colecciones y hechos
@Getter
public class Fuente {
    private Long id;

    public Fuente(Long id) {
        this.id = id;
    }
}
