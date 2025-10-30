package ar.edu.utn.frba.dds.metaMapa.exception;

public class UsuarioYaExisteException extends RuntimeException {
    public UsuarioYaExisteException(String mensaje) {
        super(mensaje);
    }
    
    public UsuarioYaExisteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

