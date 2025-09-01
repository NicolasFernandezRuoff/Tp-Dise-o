package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@Builder
public class HechoConsensuado {
    private final Long idHecho;
    private final String idColeccion;
    private final Long idFuente;
    private final OrigenHecho origenHecho;
    private final Date lastUpdate;

}
