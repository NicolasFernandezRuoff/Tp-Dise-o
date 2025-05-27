package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import java.util.Objects;

public class FuenteKey {
    private final OrigenHecho origen;
    private final Long idFuente;

    public FuenteKey(OrigenHecho origen, Long idFuente) {
        this.origen = origen;
        this.idFuente = idFuente;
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