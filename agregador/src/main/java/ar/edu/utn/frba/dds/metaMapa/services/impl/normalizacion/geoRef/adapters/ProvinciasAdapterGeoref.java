package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.Centroide;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefProvincia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefProvinciasResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefUbicacionResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class ProvinciasAdapterGeoref {

    private final WebClient webClient;
    private final GeorefProperty properties;
    private static final Duration GEOREF_TIMEOUT = Duration.ofSeconds(5);

    public ProvinciasAdapterGeoref(GeorefProperty properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    public Flux<GeorefProvincia> buscarProvincias() {
        return webClient.get()
                .uri(properties.getUrlProvincias())
                .retrieve()
                .bodyToFlux(GeorefProvinciasResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .flatMap(GP -> Flux.fromIterable(GP.provincias()));
    }

    public Mono<Provincia> searchProvincia(String nombreProvincia) {
        return webClient.get()
                .uri(uriBuilder ->
                        uriBuilder
                                .path(properties.getUrlMunicipios())
                                .queryParam("nombre", nombreProvincia)
                                .queryParam("max", 1) // solo queremos la primera coincidencia
                                .build())
                .retrieve()
                .bodyToMono(GeorefProvinciasResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .onErrorResume(e -> Mono.empty())
                .flatMap(response -> {
                    if (response.provincias() == null || response.provincias().isEmpty()) {
                        // no se encontró nada
                        return Mono.empty();
                    }
                    Provincia provincia = Provincia.builder()
                            .nombre(response.provincias().get(0).nombre())
                            .build();
                    return Mono.just(provincia);
                });
    }


}