package ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados;

import java.io.FileNotFoundException;

public class Archivo404 extends RuntimeException {
    public Archivo404(String mensaje, FileNotFoundException e) {
        super(mensaje);
    }
}
