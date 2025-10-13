package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;

public class UbicacionCannotBeNullException extends RuntimeException {
    public UbicacionCannotBeNullException(Long id, OrigenHecho origen) {
        super("La ubicación del Hecho: " + id + " de Origen " + origen + " no puede ser nula");
    }
}
