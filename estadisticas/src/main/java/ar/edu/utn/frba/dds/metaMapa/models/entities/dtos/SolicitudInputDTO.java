package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;

public class SolicitudInputDTO {
    private Long id;
    private EstadoSolicitud estado;
    private Long idHecho;

    public Solicitud fromEntity() {
        return Solicitud.builder()
                .estadoSolicitud(estado)
                .hecho(Hecho.builder()
                        .id(id)
                        .build())
                .id(id)
                .build();
    }
}
