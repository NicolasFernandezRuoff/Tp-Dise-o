package ar.edu.utn.frba.dds.metaMapa.models.errorHandler;

import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ApiClientException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEncontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Arrays;

@ControllerAdvice
public class ErrorHandler {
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
            error.setStacktrace(null); // o ""
        }

        return error;
    }

    @ExceptionHandler(RecursoNoEncontrado.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeNoEncontrado(RecursoNoEncontrado e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(ApiClientException.class)
    public ResponseEntity<ErrorDTO> manejarErrorApiCliente(ApiClientException e) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildErrorDTO(e, HttpStatus.INTERNAL_SERVER_ERROR));
    }

}
