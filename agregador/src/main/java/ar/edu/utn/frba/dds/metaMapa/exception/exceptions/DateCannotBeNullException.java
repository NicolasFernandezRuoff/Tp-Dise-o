package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;

public class DateCannotBeNullException extends RuntimeException {
    public DateCannotBeNullException(Long id, OrigenHecho origen) {
        super("La fecha del Hecho: " + id + " de Origen: " + origen + " no puede ser nula");
    }
}
