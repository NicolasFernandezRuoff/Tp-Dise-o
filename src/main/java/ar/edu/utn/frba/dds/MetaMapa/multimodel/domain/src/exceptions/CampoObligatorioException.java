package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions;

public class CampoObligatorioException extends Exception {
    public CampoObligatorioException(String campo) {
        super("El campo " + campo + " es obligatorio.");
    }
}

