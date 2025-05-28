package ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class AlreadyCancelled extends RuntimeException {
    public AlreadyCancelled(String message) {
        super(message);
    }
}
