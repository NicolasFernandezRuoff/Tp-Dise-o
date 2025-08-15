package ar.edu.utn.frba.dds.metaMapa.models.keys;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

public class HechoKey {
    private final Long idHecho;
    private final FuenteKey fuenteKey;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public HechoKey(@JsonProperty("idHecho") Long idHecho,
                    @JsonProperty("fuenteKey") FuenteKey fuenteKey) {
        this.idHecho = idHecho;
        this.fuenteKey = fuenteKey;
    }

    public Long getIdHecho() {
        return idHecho;
    }

    public FuenteKey getFuenteKey() {
        return fuenteKey;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idHecho, fuenteKey);
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof HechoKey)) return false;
        if(obj == this) return true;
        return idHecho.equals(((HechoKey) obj).idHecho)
                && fuenteKey.equals(((HechoKey) obj).fuenteKey);
    }
}
