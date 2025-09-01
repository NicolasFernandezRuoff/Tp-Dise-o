package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Tira 400 en caso de error
public class CampoObligatorioException extends RuntimeException {
    public CampoObligatorioException(String message) {
        super(message);
    }
}