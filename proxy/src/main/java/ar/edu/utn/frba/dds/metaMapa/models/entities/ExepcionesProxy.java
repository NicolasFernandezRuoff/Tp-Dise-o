package ar.edu.utn.frba.dds.metaMapa.models.entities;


import ar.edu.utn.frba.dds.metaMapa.models.entities.ErroresPersonalizados.Hecho404;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ExepcionesProxy {

    @ExceptionHandler(Hecho404.class) // captura el error de Hecho404
    public ResponseEntity<String> manejarHecho404(Hecho404 e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
}
