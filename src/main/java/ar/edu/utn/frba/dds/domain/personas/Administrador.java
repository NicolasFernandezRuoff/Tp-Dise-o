package ar.edu.utn.frba.dds.domain.personas;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.domain.solicitud.SolicitudDeEliminacion;

public class Administrador {
    private String nombre;

    public Administrador(String nombre) {
        this.nombre = nombre;
    }

    public void etiquetarHecho(Hecho unHecho, String etiqueta) {
        unHecho.agregarEtiqueta(etiqueta);
    }

    public void aceptarSolicitud(SolicitudDeEliminacion unSolicitud) {
        unSolicitud.aceptarSolicitud();
    }

    public void rechazarSolicitud(SolicitudDeEliminacion unSolicitud) {
        unSolicitud.rechazarSolicitud();
    }
}