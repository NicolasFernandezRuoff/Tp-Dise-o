package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Solicitud {
    private Long id;
    private Hecho hecho;
    private EstadoSolicitud estadoSolicitud;
}
