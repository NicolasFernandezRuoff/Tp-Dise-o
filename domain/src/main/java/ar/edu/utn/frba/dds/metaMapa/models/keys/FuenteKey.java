package ar.edu.utn.frba.dds.metaMapa.models.keys;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public class FuenteKey {
    private final OrigenHecho origen;
    private final Long idFuente;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public FuenteKey(@JsonProperty("origen") OrigenHecho origen,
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
        if(!(o instanceof FuenteKey)) return false;
        if(o == this) return true;
        return origen.equals(((FuenteKey) o).origen) &&
                idFuente.equals(((FuenteKey) o).idFuente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(origen, idFuente);
    }
}

