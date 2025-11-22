package ar.edu.utn.frba.dds.metaMapa.exception;

/**
 * Excepción lanzada cuando se intenta crear un usuario que ya existe en el sistema
 */
public class UsuarioYaExisteException extends RuntimeException {
    
    public UsuarioYaExisteException(String message) {
        super(message);
    }
    
    public UsuarioYaExisteException(String message, Throwable cause) {
        super(message, cause);
    }
}

