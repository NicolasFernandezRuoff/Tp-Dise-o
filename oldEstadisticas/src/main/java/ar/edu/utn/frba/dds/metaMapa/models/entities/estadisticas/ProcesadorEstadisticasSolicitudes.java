package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasSolicitudesSpam;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorSolicitudes;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.IGestor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProcesadorEstadisticasSolicitudes {
    private GestorSolicitudes gestorSolicitudes;
    private EstadisticasSolicitudesSpam estadisticasSpam;
    private ElaboradorEstadisticasSolicitudesSpam elaboradorEstadisticasSolicitudesSpam;

    public ProcesadorEstadisticasSolicitudes() {
        this.gestorSolicitudes = new GestorSolicitudes();
        this.elaboradorEstadisticasSolicitudesSpam = new ElaboradorEstadisticasSolicitudesSpam();
    }

    public void obtenerEstadisticas() {
        this.estadisticasSpam = elaboradorEstadisticasSolicitudesSpam.elaborarEstadicias(gestorSolicitudes.solicitar());
    }

}
