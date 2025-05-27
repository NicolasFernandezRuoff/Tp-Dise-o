package ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Tira 400 en caso de error
public class HechoValidationException extends RuntimeException {
    public HechoValidationException(String message) {
        super(message);
    }
}
