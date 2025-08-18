package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class HechoHashCode {
    private final Long idHecho;
    private final FuenteHashCode fuenteHashCode;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public HechoHashCode(@JsonProperty("idHecho") Long idHecho,
                    @JsonProperty("fuenteKey") FuenteHashCode fuenteHashCode) {
        this.idHecho = idHecho;
        this.fuenteHashCode = fuenteHashCode;
    }

    public Long getIdHecho() {
        return idHecho;
    }

    public FuenteHashCode getFuenteKey() {
        return fuenteHashCode;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idHecho, fuenteHashCode);
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof HechoHashCode)) return false;
        if(obj == this) return true;
        return idHecho.equals(((HechoHashCode) obj).idHecho)
                && fuenteHashCode.equals(((HechoHashCode) obj).fuenteHashCode);
    }
}
