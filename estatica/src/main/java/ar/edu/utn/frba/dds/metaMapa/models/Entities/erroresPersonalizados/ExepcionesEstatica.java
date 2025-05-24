package ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ExepcionesEstatica {

    @ExceptionHandler(Fuente404.class)
    public ResponseEntity<String> manejarFuente404(Fuente404 e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(Archivo404.class)
    public ResponseEntity<String> manejarArchivoNoEncontrado(Archivo404 e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(FormatoInvalido400.class)
    public ResponseEntity<String> manejarArchivoFormatoInvalido(FormatoInvalido400 e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @ExceptionHandler(Lectura500.class)
    public ResponseEntity<String> manejarErrorInternoLecturaArchivo(Lectura500 e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
    }

    @ExceptionHandler(ArchivoInvalidoException.class)
    public ResponseEntity<String> manejarErrorInternoLecturaArchivo(ArchivoInvalidoException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
    }
}
