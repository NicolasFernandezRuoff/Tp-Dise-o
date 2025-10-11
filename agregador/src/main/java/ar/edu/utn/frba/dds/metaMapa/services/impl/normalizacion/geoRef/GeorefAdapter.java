package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.GeorefException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.*;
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

    public Mono<Ubicacion> locationNormalizer(UbicacionInputDTO ubicacion) {
        String latitud = ubicacion.getLat();
        String longitud = ubicacion.getLon();

        return this.webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlUbicacion())
                        .queryParam("lat", latitud)
                        .queryParam("lon", longitud)
                        .build())
                .retrieve()
                .bodyToMono(GeorefUbicacionResponse.class)
                .onErrorResume(e -> {
                    System.err.println("[GeorefAdapter] Error al llamar a GeoRef: " + e.getMessage());
                    return Mono.error(new GeorefException("Error al comunicarse con GeoRef", e));
                })
                .flatMap(response -> {
                    //if (response == null || response.ubicacion() == null) {
                    //    return Mono.just(ubicacion);
                    //}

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
                    System.out.println(ubicacionNormalizada.getLocalidad().getMunicipio().getNombre());
                    return Mono.just(ubicacionNormalizada);
                });
    }

    private Provincia createProvincia(GeorefUbicacionResponse response, Pais pais) {
        Provincia provincia = new Provincia();
        if (response.ubicacion().provincia().nombre() == null){
            throw new GeorefException("La provincia es obligatoria");
        }
        provincia.setNombre(response.ubicacion().provincia().nombre());
        provincia.setPais(pais);
        return provincia;
    }

    private Municipio createMunicipio(GeorefUbicacionResponse response, Provincia provincia) {
        Municipio municipio = new Municipio();
        municipio.setNombre(response.ubicacion().municipio() != null ? response.ubicacion().municipio().nombre() : DEFAULT);
        municipio.setProvincia(provincia);
        return municipio;
    }

    private Localidad createLocalidad(GeorefUbicacionResponse response, Municipio municipio) {
        Localidad localidad = new Localidad();
        localidad.setNombre(DEFAULT); // la api no te da esto
        localidad.setMunicipio(municipio);
        return localidad;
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


    public Mono<Centroide> centroideMunicipio(String nombre){
        return webClient.get()
                .uri(properties.getUrlProvincias())
                .retrieve()
                .bodyToMono(GeorefMunicipiosResponse.class)
                .map(m -> m.municipios().get(0).centroide());
    }

    public Mono<Centroide> centroideProvincia(String nombre){
        return webClient.get()
                .uri(properties.getUrlProvincias())
                .retrieve()
                .bodyToMono(GeorefProvinciasResponse.class)
                .map(p -> p.provincias().get(0).centroide());
    }

    public Mono<Centroide> centroideLocalidad(String nombre){
        return webClient.get()
                .uri(properties.getUrlProvincias())
                .retrieve()
                .bodyToMono(GeorefLocalidadesResponse.class)
                .map(l -> l.localidades().get(0).centroide());
    }
}