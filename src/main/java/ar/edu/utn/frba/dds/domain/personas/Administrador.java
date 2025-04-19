package ar.edu.utn.frba.dds.domain.personas;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.solicitud.SolicitudDeEliminacion;

public class Administrador {
    private String nombre;

    public Administrador(String nombre) {
        this.nombre = nombre;
    }

    public void etiquetarHecho(Hecho unHecho) {
        // ToDo
    }

    public void aceptarSolicitud(SolicitudDeEliminacion unSolicitud) {
        //todo, hay que enconrar una forma de que el hecho quede "marcado" para que no se muestre en las colecciones
    }

    public void rechazarSolicitud(SolicitudDeEliminacion unSolicitud) {
        //todo, se tiene que eliminar la solicitud
    }
}