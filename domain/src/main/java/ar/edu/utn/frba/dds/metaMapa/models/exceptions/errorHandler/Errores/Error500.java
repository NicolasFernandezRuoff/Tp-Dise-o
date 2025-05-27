package ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores;

public class Error500 extends RuntimeException{
    public Error500(String message) {
        super(message);

    }
}