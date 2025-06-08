package ar.edu.utn.frba.dds.metaMapa.models.errorHandler;

import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.Error404;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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

    @ExceptionHandler(Error404.class)
    public ResponseEntity<ErrorDTO> manejarErrorDeNoEncontrado(Error404 e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildErrorDTO(e, HttpStatus.NOT_FOUND));
    }

    public <T> Flux<T> handle(ClientResponse respuesta) {
        HttpStatusCode estado = respuesta.statusCode();
        return respuesta.bodyToFlux(String.class)
                .flatMap(body -> Flux.error(new RuntimeException("Error HTTP " + estado.value() + ": " + body)));
    }

    public <T> Mono<T> handleMono(ClientResponse respuesta) {
        HttpStatusCode estado = respuesta.statusCode();
        return respuesta.bodyToMono(String.class)
                .flatMap(body -> Mono.error(new RuntimeException("Error HTTP " + estado.value() + ": " + body)));
    }

    public static <T> Mono<T> onErrorResume(Throwable ex) {
        if (ex instanceof WebClientResponseException we) {
            return Mono.error(new RuntimeException("HTTP Error " + we.getRawStatusCode() + ": " + we.getResponseBodyAsString()));
        }
        return Mono.error(new RuntimeException("Error en la comunicación con el servidor remoto", ex));
    }

    public static <T> Mono<T> onErrorResumeMono(Throwable ex) {
        if (ex instanceof WebClientResponseException we) {
            return Mono.error(new RuntimeException("HTTP Error " + we.getRawStatusCode() + ": " + we.getResponseBodyAsString()));
        }
        return Mono.error(new RuntimeException("Error en la comunicación con el servidor remoto", ex));
    }
}
