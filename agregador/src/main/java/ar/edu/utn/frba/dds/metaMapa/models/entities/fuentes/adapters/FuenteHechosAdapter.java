package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.ConsensoService;
import io.sentry.Sentry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.ClientResponse;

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

    public List<HechoInputDTO> getHechos(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        try {
            this.webClient = WebClient.builder()
                    .baseUrl(baseUrl)
                    .build();

            String fullPath = resourcePath + "/hechos";
            System.out.println(baseUrl + fullPath);

            WebClient.RequestHeadersSpec<?> request = webClient.get().uri(uriBuilder -> {
                uriBuilder.path(fullPath);
                if (lastUpdate != null) {
                    uriBuilder.queryParam("lastUpdate", lastUpdate);
                }
                return uriBuilder.build();
            });

            return request
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), this::manejarErrorHttp)
                    .bodyToFlux(HechoInputDTO.class)
                    .timeout(FUENTE_TIMEOUT)
                    .collectList()
                    .block(FUENTE_TIMEOUT);
        } catch (Exception e) {
            logger.error("Ocurrió un error al utilizar el Adapter de Fuentes: {}", e.getMessage());
            Sentry.captureException(e);
            throw new RuntimeException("Error al obtener los hechos de la API", e);
        }
    }

    private reactor.core.publisher.Mono<? extends Throwable> manejarErrorHttp(ClientResponse response) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> {
                    String mensaje = String.format("HTTP %d al consumir la fuente. Body: %s", response.statusCode().value(), body);
                    logger.error(mensaje);
                    return reactor.core.publisher.Mono.error(new RuntimeException(mensaje));
                });
    }
}
