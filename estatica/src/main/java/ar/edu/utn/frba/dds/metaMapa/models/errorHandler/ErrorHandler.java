package ar.edu.utn.frba.dds.metaMapa.models.errorHandler;

import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeLectura;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeAcceso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Arrays;

@ControllerAdvice
public class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class.getName());

    @Value("${app.enProduccion}")
    private boolean mostrarStacktrace;

    private ErrorDTO buildErrorDTO(Exception e, HttpStatus status) {
        ErrorDTO error = new ErrorDTO();
        error.setStatus(status.value());
        error.setError(status.getReasonPhrase());
        error.setMessage(e.getMessage());
        error.setException(e.getClass().getSimpleName());

        if (mostrarStacktrace) {
            error.setStacktrace(Arrays.toString(e.getStackTrace()));
        } else {
            error.setStacktrace(null);
        }

        return error;
    }

    @ExceptionHandler(RecursoNoEnocontrado.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeNoEncontrado(RecursoNoEnocontrado e) {
        log.warn("Recurso no encontrado: {}", e.getMessage(), e);
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(ErrorDeLectura.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeLectura(ErrorDeLectura e) {
        log.warn("Error de lectura: {}", e.getMessage(), e);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildErrorDTO(e, HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(ErrorDeAcceso.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeAcceso(ErrorDeAcceso e) {
        log.warn("Acceso prohibido: {}", e.getMessage(), e);
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(buildErrorDTO(e, HttpStatus.FORBIDDEN));
    }

    @ExceptionHandler(ObjetoNoNuloException.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeObjetoNoNulo(ObjetoNoNuloException e) {
        log.warn("Error de validación (objeto no nulo donde debía ser null): {}", e.getMessage(), e);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildErrorDTO(e, HttpStatus.BAD_REQUEST));
    }
}
