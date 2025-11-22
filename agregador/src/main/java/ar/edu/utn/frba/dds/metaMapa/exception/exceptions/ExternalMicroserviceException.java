package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

public class ExternalMicroserviceException extends RuntimeException {
    public ExternalMicroserviceException(String message) {
        super("Error al consumir servicio externo. " + message);
    }
}
