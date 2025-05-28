package ar.edu.utn.frba.dds.metaMapa.models.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SolicitudDeEliminacionDTO {

    //@NotNull(message = "el id de la solicitud es obligatoria")
    private Long idSolicitud;

    @NotNull(message = "El id del hecho es obligatorio")
    private HechoKey hechoKey;

    @Size(min = 20, message = "El motivo de eliminación debe tener al menos 500 caracteres")
    private String motivoDeEliminacion;

    private CambioDeEstado estadoReciente;


//    @NotNull(message = "El id del usuario es obligatorio")
//    private Long idContribuyente;

}
