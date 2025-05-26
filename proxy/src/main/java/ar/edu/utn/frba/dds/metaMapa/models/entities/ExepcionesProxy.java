package ar.edu.utn.frba.dds.metaMapa.models.entities;


import ar.edu.utn.frba.dds.metaMapa.models.entities.ErroresPersonalizados.Fuente404;
import ar.edu.utn.frba.dds.metaMapa.models.entities.ErroresPersonalizados.Hecho404;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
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

    @ExceptionHandler(Fuente404.class) // captura el error de Fuente404
    public ResponseEntity<String> manejarFuente404(Fuente404 e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    //TODO manejo error general
    //@ExceptionHandler(Error404.class) // captura el error de Fuente404
    //public ResponseEntity<String> manejarFuente404(Error404 e) {
   //     return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
   // }

}
