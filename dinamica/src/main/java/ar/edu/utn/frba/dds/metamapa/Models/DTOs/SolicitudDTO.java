package ar.edu.utn.frba.dds.metamapa.Models.DTOs;

import ar.edu.utn.frba.dds.MetaMapa.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.entities.FuenteDinamica.EstadosSolicitud;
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