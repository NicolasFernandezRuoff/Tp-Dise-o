package ar.edu.utn.frba.dds.metamapa.Models.Errors;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Arrays;

@ControllerAdvice
public class ErrorHandler {

    private ErrorDTO buildErrorDTO(Exception e, HttpStatus status) {
        ErrorDTO error = new ErrorDTO();
        error.setStatus(status.value());
        error.setError(status.getReasonPhrase());
        error.setMessage(e.getMessage());
        error.setException(e.getClass().getSimpleName());
        error.setStacktrace(Arrays.toString(e.getStackTrace()));
        return error;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDTO> manejarFaltaDeArgumentos(IllegalArgumentException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildErrorDTO(e, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(ErrorDeAcceso.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeAcceso(ErrorDeAcceso e) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(buildErrorDTO(e, HttpStatus.FORBIDDEN));
    }

    @ExceptionHandler(Error404.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeNoEncontrado(Error404 e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

}
