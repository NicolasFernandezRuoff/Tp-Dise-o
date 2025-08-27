package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import lombok.Getter;

import java.util.Date;

public class HechoConsensuado {
    @Getter
    private final Long idHecho;
    @Getter
    private final String idColeccion;
    private final Long idFuente;
    private final OrigenHecho origenHecho;
    private final Date lastUpdate;

    public HechoConsensuado(Long idHecho, String idColeccion, Long idFuente, OrigenHecho origenHecho, Date lastUpdate) {
        this.idHecho = idHecho;
        this.idColeccion = idColeccion;
        this.idFuente = idFuente;
        this.origenHecho = origenHecho;
        this.lastUpdate = lastUpdate;
    }
}
