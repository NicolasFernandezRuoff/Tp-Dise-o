package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.Centroide;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefProvincia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefProvinciasResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefUbicacionResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ProvinciasAdapterGeoref {

    private final WebClient webClient;
    private final GeorefProperty properties;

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
                .flatMap(GP -> Flux.fromIterable(GP.provincias()));
    }


}