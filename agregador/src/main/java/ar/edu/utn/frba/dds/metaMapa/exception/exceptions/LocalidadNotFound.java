package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

public class LocalidadNotFound extends RuntimeException {
    public LocalidadNotFound(String localidad) {
        super("Localidad: " + localidad + " no encontrada");
    }
}
