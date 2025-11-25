package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.ConsensoService;
import io.sentry.Sentry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public abstract class FuenteHechosAdapter {
    private static final Logger logger = LoggerFactory.getLogger(FuenteHechosAdapter.class);

    protected WebClient webClient;
    private static final Duration FUENTE_TIMEOUT = Duration.ofSeconds(10);

    protected FuenteHechosAdapter() {
        this.webClient = WebClient.create();
    }

    public Flux<HechoInputDTO> getHechosReactive(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        String fullUrl = baseUrl + resourcePath + "/hechos";

        // 1. Construimos la URI usando UriComponentsBuilder que sí entiende URLs completas
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(fullUrl);

        if (lastUpdate != null) {
            builder.queryParam("lastUpdate", lastUpdate);
        }

        URI uri = builder.build().toUri();

        // 2. Pasamos la URI ya fabricada al WebClient
        return webClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(
                        status -> status.is4xxClientError() || status.is5xxServerError(),
                        this::manejarErrorHttp
                )
                .bodyToFlux(HechoInputDTO.class)
                .timeout(FUENTE_TIMEOUT)
                .doOnError(e -> {
                    logger.error("[Adapter] Error obteniendo hechos: {}", e.getMessage());
                    Sentry.captureException(e);
                });
    }

    private Mono<? extends Throwable> manejarErrorHttp(ClientResponse response) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> {
                    String mensaje = String.format(
                            "HTTP %d al consumir la fuente. Body: %s",
                            response.statusCode().value(), body
                    );
                    logger.error(mensaje);
                    return Mono.error(new RuntimeException(mensaje));
                });
    }
}
