package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.GeorefException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.GeorefUbicacionResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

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

    public Mono<Ubicacion> locationNormalizer(Ubicacion ubicacion) {
        String latitud = ubicacion.getLatitud();
        String longitud = ubicacion.getLongitud();

        return this.webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlUbicacion())
                        .queryParam("lat", latitud)
                        .queryParam("lon", longitud)
                        .build())
                .retrieve()
                .bodyToMono(GeorefUbicacionResponse.class)
                .onErrorResume(e -> Mono.empty())
                .flatMap(response -> {
                    if (response == null || response.ubicacion() == null) {
                        return Mono.just(ubicacion);
                    }

                    Pais pais = new Pais();
                    pais.setNombre(DEFAULT_PAIS);

                    Provincia provincia = createProvincia(response, pais);
                    Municipio municipio = createMunicipio(response, provincia);
                    Localidad localidad = createLocalidad(response, municipio);

                    Ubicacion ubicacionNormalizada = new Ubicacion(
                            null,
                            DEFAULT,
                            latitud,
                            longitud,
                            localidad
                    );

                    return Mono.just(ubicacionNormalizada);
                });
    }

    public Provincia createProvincia(GeorefUbicacionResponse response, Pais pais) {
        Provincia provincia = new Provincia();
        if (response.ubicacion().provincia().nombre() == null){
            throw new GeorefException("La provincia es obligatoria");
        }
        provincia.setNombre(response.ubicacion().provincia().nombre());
        provincia.setPais(pais);
        return provincia;
    }

    public Municipio createMunicipio(GeorefUbicacionResponse response, Provincia provincia) {
        Municipio municipio = new Municipio();
        municipio.setNombre(response.ubicacion().municipio() != null ? response.ubicacion().municipio().nombre() : DEFAULT);
        municipio.setProvincia(provincia);
        return municipio;
    }

    public Localidad createLocalidad(GeorefUbicacionResponse response, Municipio municipio) {
        Localidad localidad = new Localidad();
        localidad.setNombre(DEFAULT); // la api no te da esto
        localidad.setMunicipio(municipio);
        return localidad;
    }
}