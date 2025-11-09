package ar.edu.utn.frba.dds.metaMapa.exceptions;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("¡El mail ingresado ya existe!");
    }
}
