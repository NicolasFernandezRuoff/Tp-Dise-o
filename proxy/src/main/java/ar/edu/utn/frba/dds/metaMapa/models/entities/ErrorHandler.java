package ar.edu.utn.frba.dds.metaMapa.models.entities;

import ar.edu.utn.frba.dds.metaMapa.models.entities.ErroresPersonalizados.Hecho404;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
public class ErrorHandler { // Errroes de de gets a APIs o a metamapas
    private static final Logger logger = LoggerFactory.getLogger(ErrorHandler.class);

    // Errores de tipo clinete
    public <T> Mono<T> handle(ClientResponse respuesta) {
        HttpStatusCode estado = respuesta.statusCode(); // A la respuesta le saco el codigo estaod
        return respuesta.bodyToMono(String.class)
                .flatMap(body -> {
                    logger.error("Error HTTP {}:{}", estado.value(), body);
                    return Mono.error(new RuntimeException("Error HTTP " + estado.value() + ": " + body));
                });
    }

    public static <T> Mono<T> onErrorResume(Throwable ex) {
        logger.error("Error inesperado en WebClient: {}", ex.getMessage(), ex);
        if (ex instanceof WebClientResponseException) { // porque no todos los errores son te tipo WebClientResponseException
            WebClientResponseException we = (WebClientResponseException) ex; // Se castea porque la clase WebClientResponseException tiene los chiches para los erroers
            return Mono.error(new RuntimeException("HTTP Error " + we.getRawStatusCode() + ": " + we.getResponseBodyAsString()));
        }
        return Mono.error(new RuntimeException("Error en la comunicación con el servidor remoto", ex));
    }

}
