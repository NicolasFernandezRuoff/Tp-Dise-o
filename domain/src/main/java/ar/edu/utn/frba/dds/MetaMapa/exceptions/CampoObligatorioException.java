package ar.edu.utn.frba.dds.MetaMapa.exceptions;



public class CampoObligatorioException extends Exception {
    public CampoObligatorioException(String campo) {
        super("El campo " + campo + " es obligatorio.");
    }
}

