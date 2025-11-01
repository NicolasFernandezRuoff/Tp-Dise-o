package ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;

import java.time.LocalDateTime;
import java.util.List;

public class ElaboradorEstadisticasSolicitudesSpam {

    public EstadisticasSolicitudesSpam elaborarEstadisticas(List<Solicitud> solicitudes) {
        if (solicitudes == null) {
            solicitudes = java.util.Collections.emptyList();
        }
        
        long cantidadSolicitudes = solicitudes.size();
        long cantidadSpam = solicitudes.stream()
                .filter(s -> s != null)
                .filter(s -> {
                    EstadoSolicitud estado = s.getEstadoSolicitud();
                    // Verificar que el estado no sea null antes de comparar
                    if (estado == null) {
                        return false;
                    }
                    return EstadoSolicitud.RECHAZADA_SPAM.equals(estado);
                })
                .count();

        LocalDateTime fechaElaboracion = LocalDateTime.now();
        return EstadisticasSolicitudesSpam
                .builder()
                .cantidadSpam(cantidadSpam)
                .fechaElaboracion(fechaElaboracion)
                .cantidadSolicitudes(cantidadSolicitudes)
                .build();
    }
}
