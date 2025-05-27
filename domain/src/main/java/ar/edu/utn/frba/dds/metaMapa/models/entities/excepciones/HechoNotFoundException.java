package ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones;

import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // Tira 404 en caso de error
public class HechoNotFoundException extends RuntimeException {
    public HechoNotFoundException(HechoKey hechoKey) {
        super("¡Hecho con ID:" + hechoKey + " no encontrado!");
    }
}
