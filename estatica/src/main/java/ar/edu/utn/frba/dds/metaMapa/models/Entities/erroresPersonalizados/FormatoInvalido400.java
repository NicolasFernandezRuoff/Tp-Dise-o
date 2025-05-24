package ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados;

public class FormatoInvalido400 extends RuntimeException {
    public FormatoInvalido400(String mensaje, Exception e) {
        super(mensaje);
    }
}