package ar.edu.utn.frba.dds.metaMapa.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super("¡El usuario con ID " + id + " no existe!");
    }
}

