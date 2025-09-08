package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Fuente {
    private final Long id;
    private final Origen tipoFuente;

    public Fuente(Long id, Origen tipoFuente) {
        this.id = id;
        this.tipoFuente = tipoFuente;
    }
}
