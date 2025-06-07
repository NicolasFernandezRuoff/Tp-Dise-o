package ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler;

import ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones.*;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.Error404;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.Error500;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.ErrorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.ErrorDeAcceso;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

//@Component
//@ControllerAdvice
public class ErrorHandler {
    private static final Logger logger = LoggerFactory.getLogger(ErrorHandler.class);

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

    @ExceptionHandler(Error500.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeNoEncontrado(Error500 e) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildErrorDTO(e, HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(AlreadyCancelled.class)
    public ResponseEntity<ErrorDTO> manejoErrorBadRequest(AlreadyCancelled e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildErrorDTO(e, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(ColeccionNotFoundException.class)
    public ResponseEntity<ErrorDTO> manejoErrorBadRequest(ColeccionNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(HechoNotFoundException.class)
    public ResponseEntity<ErrorDTO> manejoErrorBadRequest(HechoNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(SolicitudNotFoundException.class)
    public ResponseEntity<ErrorDTO> manejoErrorBadRequest(SolicitudNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(HechoValidationException.class)
    public ResponseEntity<ErrorDTO> manejoErrorBadRequest(HechoValidationException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildErrorDTO(e, HttpStatus.BAD_REQUEST));
    }

    // Errores de tipo clinete
    public <T> Flux<T> handle(ClientResponse respuesta) {
        HttpStatusCode estado = respuesta.statusCode(); // A la respuesta le saco el codigo estaod
        return respuesta.bodyToFlux(String.class)
                .flatMap(body -> {
                    logger.error("Error HTTP {}:{}", estado.value(), body);
                    return Flux.error(new RuntimeException("Error HTTP " + estado.value() + ": " + body));
                });
    }

    public <T> Mono<T> handleMono(ClientResponse respuesta) {
        HttpStatusCode estado = respuesta.statusCode(); // A la respuesta le saco el codigo estaod
        return respuesta.bodyToMono(String.class)
                .flatMap(body -> {
                    logger.error("Error HTTP {}:{}", estado.value(), body);
                    return Mono.error(new RuntimeException("Error HTTP " + estado.value() + ": " + body));
                });
    }

    public static <T> Flux<T> onErrorResume(Throwable ex) {
        logger.error("Error inesperado en WebClient: {}", ex.getMessage(), ex);
        if (ex instanceof WebClientResponseException) { // porque no todos los errores son te tipo WebClientResponseException
            WebClientResponseException we = (WebClientResponseException) ex; // Se castea porque la clase WebClientResponseException tiene los chiches para los erroers
            return Flux.error(new RuntimeException("HTTP Error " + we.getRawStatusCode() + ": " + we.getResponseBodyAsString()));
        }
        return Flux.error(new RuntimeException("Error en la comunicación con el servidor remoto", ex));
    }

    public static <T> Mono<T> onErrorResumeMono(Throwable ex) {
        logger.error("Error inesperado en WebClient: {}", ex.getMessage(), ex);
        if (ex instanceof WebClientResponseException) { // porque no todos los errores son te tipo WebClientResponseException
            WebClientResponseException we = (WebClientResponseException) ex; // Se castea porque la clase WebClientResponseException tiene los chiches para los erroers
            return Mono.error(new RuntimeException("HTTP Error " + we.getRawStatusCode() + ": " + we.getResponseBodyAsString()));
        }
        return Mono.error(new RuntimeException("Error en la comunicación con el servidor remoto", ex));
    }

}
