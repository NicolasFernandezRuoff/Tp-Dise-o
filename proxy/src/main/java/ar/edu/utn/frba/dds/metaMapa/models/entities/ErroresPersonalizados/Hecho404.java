package ar.edu.utn.frba.dds.metaMapa.models.entities.ErroresPersonalizados;

public class Hecho404 extends RuntimeException{
    public Hecho404(String message) {
        super(message);
    }
}
