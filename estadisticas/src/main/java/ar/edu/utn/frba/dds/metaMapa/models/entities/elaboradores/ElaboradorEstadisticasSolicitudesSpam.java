package ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ElaboradorEstadisticasSolicitudesSpam {

    public EstadisticasSolicitudesSpam elaborarEstadisticas(List<Solicitud> solicitudes) {
        long cantidadSolicitudes = solicitudes.size();
        long cantidadSpam = solicitudes.stream()
                .filter(s -> s.getEstadoSolicitud().equals(EstadoSolicitud.RECHAZADA_SPAM))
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
