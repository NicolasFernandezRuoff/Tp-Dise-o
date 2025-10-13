package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SolicitudDeEliminacionOutputDTO {

    private Long idContribuyente;

    @NotNull(message = "El hecho es obligario")
    private Long idHecho;

    @Size(min = 20, message = "El motivo de eliminación debe tener al menos 500 caracteres")
    private String motivoDeEliminacion;

    private CambioDeEstadoOutputDTO estadoReciente;

    private Long idSolicitud;
}
