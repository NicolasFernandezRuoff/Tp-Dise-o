package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IProxyAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import io.sentry.Sentry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

public class ProxyAdapter extends FuenteHechosAdapter implements IProxyAdapter {
    private static final ProxyAdapter instance = new ProxyAdapter();
    private static final Logger logger = LoggerFactory.getLogger(ProxyAdapter.class);

    private static final Duration PROXY_TIMEOUT = Duration.ofSeconds(10);

    private ProxyAdapter() {}

    @Override
    public List<Coleccion> getColecciones(String baseUrl, String resourcePath) {
        String uri = String.format("%s%s/colecciones", baseUrl, resourcePath);

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(ColeccionInputDTO.class)
                .timeout(PROXY_TIMEOUT)
                .map(ColeccionMapper::toDomain)
                .onErrorResume(e -> {
                    logger.info("Error al querer consumir Colecciones de Proxy");
                    Sentry.captureException(e);
                    return Mono.error(e);
                })
                .collectList()
                .block(PROXY_TIMEOUT);
    }

    public static ProxyAdapter getInstance() {
        return instance;
    }

}

