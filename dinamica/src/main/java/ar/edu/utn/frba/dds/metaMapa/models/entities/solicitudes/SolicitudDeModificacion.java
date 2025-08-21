package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes;


import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SolicitudDeModificacion {
    private Long idHecho;
    private Long idModificacion;
    private Hecho solicitudDehecho;
    private EstadoModificacion estado;
}
