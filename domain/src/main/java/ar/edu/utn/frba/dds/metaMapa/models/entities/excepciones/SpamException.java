package ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Tira 404 en caso de error
public class SpamException extends RuntimeException {
    public SpamException(String message) {
        super(message);
    }
}
