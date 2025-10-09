package ar.edu.utn.frba.dds.metaMapa.models.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SolicitudDeEliminacionDTO {

    private Long idContribuyente;

    @NotNull(message = "El hecho es obligario")
    private Long idHecho;

    @Size(min = 20, message = "El motivo de eliminación debe tener al menos 500 caracteres")
    private String motivoDeEliminacion;

    private String estadoReciente; // Cambiar

    private Long idSolicitud;
}
