package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // Tira 404 en caso de error
public class HechoNotFoundException extends RuntimeException {
    public HechoNotFoundException(HechoHashCode hechoHS) {
        super("¡Hecho con ID:" + hechoHS.getIdHecho() +
                " - " + hechoHS.getFuenteKey().getOrigen() + "no encontrado!");
    }
}
