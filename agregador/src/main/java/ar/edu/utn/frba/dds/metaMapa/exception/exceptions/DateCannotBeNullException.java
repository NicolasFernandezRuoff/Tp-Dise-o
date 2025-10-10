package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

public class DateCannotBeNullException extends RuntimeException {
    public DateCannotBeNullException(Long id) {
        super("La fecha del Hecho " + id + " no puede ser nula");
    }
}
