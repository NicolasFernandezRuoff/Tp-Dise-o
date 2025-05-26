package ar.edu.utn.frba.dds.metamapa.Models.Errors;

public class Error404 extends RuntimeException{
    public Error404(String message) {
        super(message);

    }
}