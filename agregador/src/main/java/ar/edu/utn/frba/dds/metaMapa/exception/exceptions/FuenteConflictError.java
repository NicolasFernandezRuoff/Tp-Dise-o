package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class FuenteConflictError extends RuntimeException {
    public FuenteConflictError(Long id, OrigenHecho o) {
        super("¡Fuente con ID: " + id + " - " + o + " ya se encuentra dentro de la colección!");
    }
}
