package ar.edu.utn.frba.dds.metaMapa.exceptions;



public class CampoObligatorioException extends Exception {
    public CampoObligatorioException(String campo) {
        super("El campo " + campo + " es obligatorio.");
    }
}

