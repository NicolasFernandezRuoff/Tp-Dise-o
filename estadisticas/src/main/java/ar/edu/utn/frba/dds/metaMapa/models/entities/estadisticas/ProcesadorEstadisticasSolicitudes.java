package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.IGestor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//public class ProcesadorEstadisticasSolicitudes {
//    private GestorSolicitudes gestoresSolicitudes;
//
//    public ProcesadorEstadisticasSolicitudes() {
//        this.gestoresSolicitudes = new GestorSolicitudes();
//    }
//
//    public EstadisticasSolicitudesSpam obtenerEstadisticasSolicitudes() {
//        List<Solicitud> solicitudes = gestoresSolicitudes.getAdapterSolicitudes().getSolicitudes()();
//
//        long cantSpam = solicitudes.stream()
//                .filter(s -> s.getEstadoSolicitud().equals(EstadoSolicitud.RECHAZADA_SPAM))
//                .count();
//
//        long cantTotal = solicitudes.size();
//
//        return EstadisticasSolicitudesSpam.builder()
//                .cantidadSolicitudes(cantTotal)
//                .cantidadSpam(cantSpam)
//                .fechaElaboracion(LocalDateTime.now())
//                .build();
//    }
//
//}
