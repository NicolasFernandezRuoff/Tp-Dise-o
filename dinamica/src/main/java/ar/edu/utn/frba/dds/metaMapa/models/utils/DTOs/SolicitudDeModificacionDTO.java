package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;


import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.CambioEstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

@Data
@Builder
@ToString
public class SolicitudDeModificacionDTO {
    private Long idHecho;
    @JsonProperty("idModificacion")
    private Long idSolicitador;
    private HechoInputDTO solicitudDehecho;

    // Solo para output
    private CambioEstadoDTO cambioEstado;
    private Long id;
}