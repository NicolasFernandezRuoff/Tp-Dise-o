package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

public class GeorefException extends RuntimeException {

    public GeorefException(String message) {
        super(message);
    }

    public GeorefException(String message, Throwable cause) {
        super(message, cause);
    }
}
