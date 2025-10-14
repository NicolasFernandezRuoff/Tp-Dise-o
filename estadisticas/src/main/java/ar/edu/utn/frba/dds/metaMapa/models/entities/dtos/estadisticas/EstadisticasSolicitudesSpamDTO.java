package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EstadisticasSolicitudesSpamDTO {
    private long cantidadSpam;
    private long cantidadSolicitudes;
    private LocalDateTime fechaElaboracion;
}
