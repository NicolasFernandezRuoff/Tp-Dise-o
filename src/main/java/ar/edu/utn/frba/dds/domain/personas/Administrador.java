package ar.edu.utn.frba.dds.domain.personas;

import ar.edu.utn.frba.dds.domain.hechos.Coleccion;
import ar.edu.utn.frba.dds.domain.hechos.Etiqueta;
import ar.edu.utn.frba.dds.domain.solicitud.SolicitudDeEliminacion;
import lombok.Getter;

import java.util.Objects;

@Getter
public class Administrador { // Por TRAZABILIDAD
    private String nombre;
    private String apellido;
    private int identificador;

    public Administrador(String nombre, String apellido ,int identificador) {
        if (Objects.isNull(nombre)) {
            throw new IllegalArgumentException("El nombre y identificador son obligatorio.");
        }
        this.identificador = identificador;
        this.apellido = apellido;
        this.nombre = nombre;
    }

    public Coleccion crearColeccion(String titulo, String descripcion) {
        return new Coleccion(titulo, descripcion, this);
    }

    //TODO: Hace falta hacer los metos o con dejarlo declarado estamos ???
    public void agregarEtiqueta(Etiqueta etiqueta){}

    public void aceptarSolicitud(SolicitudDeEliminacion solicitud){}

    public void rechazarSolicitud(SolicitudDeEliminacion solicitud){}

}
