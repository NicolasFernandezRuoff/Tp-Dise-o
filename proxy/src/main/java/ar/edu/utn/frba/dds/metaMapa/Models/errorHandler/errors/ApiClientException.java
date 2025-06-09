package ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors;


public class ApiClientException extends RuntimeException {

    public ApiClientException(String mensaje, Throwable cause) {
        super(mensaje, cause);
    }

}