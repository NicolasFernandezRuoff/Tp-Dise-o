package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IDinamicaAdapter;
import io.sentry.Sentry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

public class DinamicaAdapter extends FuenteHechosAdapter implements IDinamicaAdapter {
    private final String deletedPath = "/eliminacion";
    private static final DinamicaAdapter instance = new DinamicaAdapter();
    private static final Duration DINAMICA_TIMEOUT = Duration.ofSeconds(10);
    private static final Logger logger = LoggerFactory.getLogger(DinamicaAdapter.class);

    private DinamicaAdapter() {
    }


    @Override
    public Void sendDeletedHecho(String baseUrl, String resourcePath, Long idHecho) {
        // resourcePath ya incluye el idFuente, ej: "/1" o "/1/hechos"
        // Necesitamos construir: baseUrl + resourcePath + /hechos/{idHecho}/eliminacion
        String uri = String.format("%s%s/hechos/%d%s", baseUrl, resourcePath, idHecho, deletedPath);
        System.out.println("Enviando a: " + uri);

        return webClient.patch()
                .uri(uri)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorResume(e -> {
                    logger.info("Error al enviar a Dinámica eliminación de Hecho con ID: {}", idHecho);
                    Sentry.captureException(e);
                    return Mono.error(e);
                })
                .block();
    }

    public static DinamicaAdapter getInstance() {
        return instance;
    }

}
