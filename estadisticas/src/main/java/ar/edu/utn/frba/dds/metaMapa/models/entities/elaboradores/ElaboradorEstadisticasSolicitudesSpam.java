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
        
        System.out.println("[ElaboradorEstadisticasSolicitudesSpam] Procesando " + cantidadSolicitudes + " solicitudes");
        
        // Filtrar solicitudes con estado null antes de procesar
        long cantidadSpam = solicitudes.stream()
                .filter(s -> {
                    if (s == null) {
                        System.err.println("[ElaboradorEstadisticasSolicitudesSpam] Solicitud es null");
                        return false;
                    }
                    System.out.println("[ElaboradorEstadisticasSolicitudesSpam] Procesando solicitud ID=" + s.getId());
                    return true;
                })
                .filter(s -> {
                    // Obtener el estado de forma segura
                    EstadoSolicitud estado = null;
                    try {
                        estado = s.getEstadoSolicitud();
                        System.out.println("[ElaboradorEstadisticasSolicitudesSpam] Solicitud ID=" + s.getId() + 
                                         " tiene estado: " + estado);
                    } catch (Exception e) {
                        System.err.println("[ElaboradorEstadisticasSolicitudesSpam] Error al obtener estado de solicitud ID=" + s.getId() + 
                                         ": " + e.getMessage());
                        e.printStackTrace();
                        return false;
                    }
                    
                    // Verificar que el estado no sea null antes de comparar
                    if (estado == null) {
                        System.err.println("[ElaboradorEstadisticasSolicitudesSpam] Advertencia: Solicitud con ID=" + s.getId() + 
                                         " tiene estadoSolicitud null, se ignorará para estadísticas");
                        return false;
                    }
                    
                    // Comparar de forma segura usando equals en el enum constante (no en el estado null)
                    boolean esSpam = EstadoSolicitud.RECHAZADA_SPAM.equals(estado);
                    System.out.println("[ElaboradorEstadisticasSolicitudesSpam] Solicitud ID=" + s.getId() + 
                                     " es spam? " + esSpam + " (estado=" + estado + ")");
                    return esSpam;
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
