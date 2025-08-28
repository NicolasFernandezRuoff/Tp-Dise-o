package ar.edu.utn.frba.dds.metaMapa.models.mapper.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SolicitudDeEliminacionDTO {

    //@NotNull(message = "el id de la solicitud es obligatoria")
    private Long idSolicitud;

    @Size(min = 20, message = "El motivo de eliminación debe tener al menos 500 caracteres")
    private String motivoDeEliminacion;


//    @NotNull(message = "El id del usuario es obligatorio")
//    private Long idContribuyente;

}