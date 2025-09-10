package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class Solicitud {
    private Long id;
    private Hecho hecho;
    private EstadoSolicitud estadoSolicitud;


}
