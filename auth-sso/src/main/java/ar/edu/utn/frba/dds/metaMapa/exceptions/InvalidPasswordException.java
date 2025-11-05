package ar.edu.utn.frba.dds.metaMapa.exceptions;

public class InvalidPasswordException extends RuntimeException {
    public InvalidPasswordException() {
        super("¡La contraseña ingresada no es correcta!");
    }
}
