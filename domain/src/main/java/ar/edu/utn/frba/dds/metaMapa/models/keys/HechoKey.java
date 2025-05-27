package ar.edu.utn.frba.dds.metaMapa.models.keys;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.FuenteKey;

import java.util.Objects;

public class HechoKey {
    private final Long idHecho;
    private final FuenteKey fuenteKey;

    public HechoKey(Long idHecho, FuenteKey fuenteKey) {
        this.idHecho = idHecho;
        this.fuenteKey = fuenteKey;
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
