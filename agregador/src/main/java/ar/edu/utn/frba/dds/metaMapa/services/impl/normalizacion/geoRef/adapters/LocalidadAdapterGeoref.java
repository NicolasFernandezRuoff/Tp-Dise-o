package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefLocalidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefLocalidadesResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class LocalidadAdapterGeoref {
    private final WebClient webClient;
    private final GeorefProperty properties;
    private static final Duration GEOREF_TIMEOUT = Duration.ofSeconds(5);

    public LocalidadAdapterGeoref(GeorefProperty properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .codecs(configurer -> configurer.defaultCodecs()
                        .maxInMemorySize(10 * 1024 * 1024)) // ToDo: ahora aumenté los MB que maneja el webClient, pero hay q hacer paginación
                .build();
    }

    public Flux<GeorefLocalidad> buscarLocalidades() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlLocalidades())
                        .queryParam("max", 5000) // Máx
                        .build())
                .retrieve()
                .bodyToFlux(GeorefLocalidadesResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .flatMap(GL -> Flux.fromIterable(GL.localidades()));
    }

    public Mono<Localidad> searchLocalidad(String nombreLocalidad) {
        return webClient.get()
                .uri(uriBuilder ->
                        uriBuilder
                                .path(properties.getUrlLocalidades())
                                .queryParam("nombre", nombreLocalidad)
                                .queryParam("max", 1) // solo queremos la primera coincidencia
                                .build())
                .retrieve()
                .bodyToMono(GeorefLocalidadesResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .onErrorResume(e -> Mono.empty())
                .flatMap(response -> {
                    if (response.localidades() == null || response.localidades().isEmpty()) {
                        // no se encontró nada
                        return Mono.empty();
                    }
                    Localidad localidad = Localidad.builder()
                            .nombre(response.localidades().get(0).nombre())
                            .build();
                    return Mono.just(localidad);
                });
    }

}
