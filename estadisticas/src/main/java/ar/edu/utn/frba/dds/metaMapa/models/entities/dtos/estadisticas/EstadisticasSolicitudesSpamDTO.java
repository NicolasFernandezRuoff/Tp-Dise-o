package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EstadisticasSolicitudesSpamDTO implements IEstadisticaDTO{
    private long cantidadSpam;
    private long cantidadSolicitudes;
    private LocalDateTime fechaElaboracion;
}
