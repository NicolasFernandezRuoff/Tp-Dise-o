package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
public class EstadisticasSolicitudesSpam {
    private long cantidadSpam;
    private long cantidadSolicitudes;
    private LocalDateTime fechaElaboracion;
}
