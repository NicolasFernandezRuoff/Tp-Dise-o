package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasSolicitudesSpam;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorSolicitudes;
import lombok.Getter;

import java.util.List;

@Getter
public class ProcesadorEstadisticasSolicitudes {
    private GestorSolicitudes gestorSolicitudes;
    private EstadisticasSolicitudesSpam estadisticaSpam;
    private ElaboradorEstadisticasSolicitudesSpam elaboradorEstadisticasSolicitudesSpam;

    public ProcesadorEstadisticasSolicitudes() {
        this.gestorSolicitudes = new GestorSolicitudes();
        this.elaboradorEstadisticasSolicitudesSpam = new ElaboradorEstadisticasSolicitudesSpam();
    }

    public void obtenerEstadisticas() {
        List<Solicitud> solicitudes = gestorSolicitudes.solicitar();
        this.generarEstadisticas(solicitudes);
    }

    private void generarEstadisticas(List<Solicitud> solicitudes) {
        this.estadisticaSpam = elaboradorEstadisticasSolicitudesSpam.elaborarEstadisticas(solicitudes);
    }
}
