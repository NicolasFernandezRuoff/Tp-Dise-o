package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class FuenteHashCode {
    private final OrigenHecho origen;
    private final Long idFuente;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public FuenteHashCode(@JsonProperty("origen") OrigenHecho origen,
                     @JsonProperty("idFuente") Long idFuente) {
        this.origen = origen;
        this.idFuente = idFuente;
    }

    public OrigenHecho getOrigen() {
        return this.origen;
    }

    public Long getIdFuente() {
        return this.idFuente;
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof FuenteHashCode)) return false;
        if(o == this) return true;
        return origen.equals(((FuenteHashCode) o).origen) &&
                idFuente.equals(((FuenteHashCode) o).idFuente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(origen, idFuente);
    }
}
