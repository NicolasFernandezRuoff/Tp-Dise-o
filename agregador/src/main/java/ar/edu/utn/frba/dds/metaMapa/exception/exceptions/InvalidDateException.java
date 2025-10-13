package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Tira 400 en caso de error
public class InvalidDateException extends RuntimeException {
    public InvalidDateException(String date) {
        super("La fecha: " + date + " no es válida");
    }
}
