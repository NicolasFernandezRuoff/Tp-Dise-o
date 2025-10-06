package ar.edu.utn.frba.dds.metaMapa.models.entities.normalizador;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.GeorefException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/*
@Component
public class GeorefAdapter {

    private final WebClient webClient;
    private final GeorefProperty properties;

    private static final String DEFAULT_PAIS = "Argentina";
    private static final String DEFAULT = "Sin especificar";

    public GeorefAdapter(GeorefProperty properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    public Ubicacion obtenerUbicacion(String latitud, String longitud) {
        GeorefUbicacionResponse response = this.webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlUbicacion())
                        .queryParam("lat", latitud)
                        .queryParam("lon", longitud)
                        .build())
                .retrieve()
                .bodyToMono(GeorefUbicacionResponse.class)
                .onErrorResume(e -> Mono.empty())
                .block();

        if (response == null || response.ubicacion() == null)
            return null;

        Pais pais = new Pais();
        pais.setNombre(DEFAULT_PAIS);

        Provincia provincia = new Provincia();
        if (response.ubicacion().provincia().nombre() != null){
            throw new GeorefException("La provincia es obligatoria");
        }
        provincia.setNombre(response.ubicacion().provincia().nombre());
        provincia.setPais(pais);

        Municipio municipio = new Municipio();
        municipio.setNombre(response.ubicacion().municipio() != null ? response.ubicacion().municipio() : DEFAULT);
        municipio.setProvincia(provincia);

        Localidad localidad = new Localidad();
        localidad.setNombre(DEFAULT); // la api no te da esto
        localidad.setMunicipio(municipio);

        return new Ubicacion(null,DEFAULT,latitud,longitud,localidad);  // la api no te da esto
    }
}*/