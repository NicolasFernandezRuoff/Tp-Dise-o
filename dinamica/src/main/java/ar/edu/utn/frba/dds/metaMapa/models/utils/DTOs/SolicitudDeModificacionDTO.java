package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;


import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SolicitudDeModificacionDTO {
    private Long idHecho;
    private Long idModificacion;
    private HechoInputDTO solicitudDehecho;
    private EstadoModificacion estado;
}