package ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors;

public class ErrorDeAcceso extends RuntimeException{
    public ErrorDeAcceso(String message, ArchivoInvalidoException e) {
        super(message);

    }
}
