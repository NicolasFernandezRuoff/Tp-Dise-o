package ar.edu.utn.frba.dds.metaMapa.exception.exceptions;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Tira 400 en caso de error
public class HechoAlreadyRequested extends RuntimeException {
    public HechoAlreadyRequested(Long idHecho) {
        super("¡Hecho con ID: " + idHecho + " ya ha sido solicitado para eliminar!");
    }

}
