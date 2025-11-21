package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.Centroide;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefMunicipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefMunicipiosResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefProvinciasResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class MunicipiosAdapterGeoref {

    private final WebClient webClient;
    private final GeorefProperty properties;
    private static final Duration GEOREF_TIMEOUT = Duration.ofSeconds(5);

    public MunicipiosAdapterGeoref(GeorefProperty properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .codecs(configurer -> configurer.defaultCodecs()
                        .maxInMemorySize(10 * 1024 * 1024)) // ToDo: ahora aumenté los MB que maneja el webClient, pero hay q hacer paginación
                .build();
    }

    public Flux<GeorefMunicipio> buscarMunicipios(){
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlMunicipios())
                        .queryParam("max", 2082) // Máx
                        .build())
                .retrieve()
                .bodyToFlux(GeorefMunicipiosResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .flatMap(GM -> Flux.fromIterable(GM.municipios()));
    }

    public Mono<Municipio> searchMunicipio(String nombreMunicipio) {
        return webClient.get()
                .uri(uriBuilder ->
                        uriBuilder
                                .path(properties.getUrlMunicipios())
                                .queryParam("nombre", nombreMunicipio)
                                .queryParam("max", 1) // solo queremos la primera coincidencia
                                .build())
                .retrieve()
                .bodyToMono(GeorefMunicipiosResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .onErrorResume(e -> Mono.empty())
                .flatMap(response -> {
                    if (response.municipios() == null || response.municipios().isEmpty()) {
                        // no se encontró nada
                        return Mono.empty();
                    }
                    Municipio municipio = Municipio.builder()
                            .nombre(response.municipios().get(0).nombre())
                            .build();
                    return Mono.just(municipio);
                });
    }

}