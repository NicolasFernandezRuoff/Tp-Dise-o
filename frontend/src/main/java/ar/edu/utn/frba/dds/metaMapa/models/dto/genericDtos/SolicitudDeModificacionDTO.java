package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import ar.edu.utn.frba.dds.metaMapa.models.enums.EstadoModificacion;
import lombok.*;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudDeModificacionDTO {
    private Long idContribuyente;
    private Long idHecho;
    private Long id;
    private HechoInputDTO solicitudDehecho;
    private CambioEstadoDinamica cambioEstado;
    private ContribuyenteDTO contribuyente;
}