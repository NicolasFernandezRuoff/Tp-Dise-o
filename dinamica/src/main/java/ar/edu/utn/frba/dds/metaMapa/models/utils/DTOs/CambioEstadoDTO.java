package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CambioEstadoDTO {
    private EstadoModificacion estado;
    private LocalDateTime fechaCambio;
}
