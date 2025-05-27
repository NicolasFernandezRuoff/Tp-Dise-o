package ar.edu.utn.frba.dds.metaMapa.models.dtos;

import ar.edu.utn.frba.dds.metaMapa.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuenteDinamica.EstadosSolicitud;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SolicitudDTO {
    private Integer idHecho;
    private Integer idSolicitud;
    private HechoInputDTO solicitudDehecho;
    private EstadosSolicitud estado;
}