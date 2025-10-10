package ar.edu.utn.frba.dds.metaMapa.models.dto;

import ar.edu.utn.frba.dds.metaMapa.models.ContribuyenteDTO;
import lombok.*;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SolicitudDeEliminacionDTO {
    private Long idSolicitud;
    private Long idContribuyente;
    private ContribuyenteDTO contribuyente;
    private Long idHecho;
    private String motivoDeEliminacion;
    private CambioDeEstadoDTO estadoReciente;
    private List<CambioDeEstadoDTO> historialCambios;
}
