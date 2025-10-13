package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class FuentesNotFound extends RuntimeException {
    public FuentesNotFound() {
        super("¡Las Fuentes no han sido cargadas todavía!");
    }
}
