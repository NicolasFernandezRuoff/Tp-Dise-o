package ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // Tira 404 en caso de error
public class SolicitudNotFoundException extends RuntimeException {

    public SolicitudNotFoundException(Long id) {
        super("¡Solicitud de ID: " + id + " no encontrada!");
    }
}