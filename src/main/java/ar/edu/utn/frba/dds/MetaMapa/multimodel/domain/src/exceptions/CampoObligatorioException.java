package src.exceptions;

import org.springframework.boot.autoconfigure.SpringBootApplication;


public class CampoObligatorioException extends Exception {
    public CampoObligatorioException(String campo) {
        super("El campo " + campo + " es obligatorio.");
    }
}

