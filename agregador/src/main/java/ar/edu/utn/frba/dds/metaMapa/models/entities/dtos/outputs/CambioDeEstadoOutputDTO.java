package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoSolicitud;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Builder
@Data
public class CambioDeEstadoOutputDTO {
    private EstadoSolicitud estado;
    private LocalDateTime fechaCambio;
}
