package ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados;

import java.io.IOException;

public class Lectura500 extends RuntimeException {
    public Lectura500(String mensaje, IOException e) {
        super(mensaje);
    }
}