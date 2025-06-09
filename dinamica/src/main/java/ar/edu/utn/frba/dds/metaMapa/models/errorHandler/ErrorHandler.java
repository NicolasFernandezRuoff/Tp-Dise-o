package ar.edu.utn.frba.dds.metaMapa.models.errorHandler;


import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArgumentoInvalido;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.ErrorDeAcceso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Arrays;

//@Component("errorHandlerModuloDinamica")
@ControllerAdvice
public class ErrorHandler {
    private static final Logger logger = LoggerFactory.getLogger(ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.ErrorHandler.class);

    private ErrorDTO buildErrorDTO(Exception e, HttpStatus status) {
        ErrorDTO error = new ErrorDTO();
        error.setStatus(status.value());
        error.setError(status.getReasonPhrase());
        error.setMessage(e.getMessage());
        error.setException(e.getClass().getSimpleName());
        error.setStacktrace(Arrays.toString(e.getStackTrace()));
        return error;
    }


    @ExceptionHandler(RecursoNoEnocontrado.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeNoEncontrado(RecursoNoEnocontrado e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(ErrorDeAcceso.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeAcceso(ErrorDeAcceso e) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(buildErrorDTO(e, HttpStatus.FORBIDDEN));
    }

    @ExceptionHandler(ArgumentoInvalido.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeArgumentoInvalido(ArgumentoInvalido e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildErrorDTO(e, HttpStatus.BAD_REQUEST));
    }


}


