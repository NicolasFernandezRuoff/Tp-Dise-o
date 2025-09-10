package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // Tira 404 en caso de error
public class FuenteNotFoundException extends RuntimeException {
    public FuenteNotFoundException(Long id, OrigenHecho origenHecho) {
        super("¡Fuente con ID: " + id + " - " + origenHecho + " no encontrada!");
    }
}
