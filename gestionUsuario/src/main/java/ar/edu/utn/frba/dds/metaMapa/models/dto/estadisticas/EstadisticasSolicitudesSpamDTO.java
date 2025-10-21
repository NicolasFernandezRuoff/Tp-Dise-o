package ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EstadisticasSolicitudesSpamDTO {
    private long cantidadSolicitudes;
    private long cantidadSpam;
}
