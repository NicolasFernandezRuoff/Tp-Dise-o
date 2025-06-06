package ar.edu.utn.frba.dds.metaMapa.dtos;

import ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoModificacion;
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