package ar.edu.utn.frba.dds.metaMapa.exceptions;

public class EmailNotFoundException extends RuntimeException {
    public EmailNotFoundException(String email) {
        super("¡El mail " + email + " no existe!");
    }
}
