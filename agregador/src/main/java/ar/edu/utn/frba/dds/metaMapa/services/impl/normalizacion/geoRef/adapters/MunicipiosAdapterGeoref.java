package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefMunicipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefMunicipiosResponse;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@Component
public class MunicipiosAdapterGeoref {

    private final WebClient webClient;
    private final GeorefProperty properties;

    public MunicipiosAdapterGeoref(GeorefProperty properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    public Flux<GeorefMunicipio> buscarMunicipios(){
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlMunicipios())
                        .queryParam("max", 5000)
                        .build())
                .retrieve()
                .bodyToFlux(GeorefMunicipiosResponse.class)
                .flatMap(GM -> Flux.fromIterable(GM.municipios()));
    }
}