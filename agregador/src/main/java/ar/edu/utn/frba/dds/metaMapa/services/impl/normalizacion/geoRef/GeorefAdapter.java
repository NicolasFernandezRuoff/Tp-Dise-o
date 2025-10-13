package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.GeorefException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones.AdapterJpaProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class GeorefAdapter {

    private final WebClient webClient;
    private final GeorefProperty properties;
    private final ILocalidadRepository localidadRepository;
    private final IProvinciaRepository provinciaRepository;
    private final IMunicipioRepository municipioRepository;

    private static final String DEFAULT_PAIS = "Argentina";
    private static final String DEFAULT = "DESCONOCIDO";

    public GeorefAdapter(GeorefProperty properties,
                         ILocalidadRepository localidadRepository,
                         IProvinciaRepository provinciaRepository,
                         IMunicipioRepository municipioRepository) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
        this.localidadRepository = localidadRepository;
        this.provinciaRepository = provinciaRepository;
        this.municipioRepository = municipioRepository;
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

                    return createProvincia(response, pais)
                            .flatMap(provincia -> createMunicipio(response, provincia)
                                    .flatMap(municipio -> createLocalidad(response, municipio)
                                            .map(localidad -> {
                                                return Ubicacion.builder()
                                                        .calleAltura(ubicacion.getCalleYAltura() != null ? ubicacion.getCalleYAltura() : DEFAULT)
                                                        .latitud(latitud)
                                                        .longitud(longitud)
                                                        .localidad(localidad)
                                                        .build();
                                            })
                                    )
                            );
                });
    }

    private Mono<Provincia> createProvincia(GeorefUbicacionResponse response, Pais pais) {
        return this.provinciaRepository.findByNombre(response.ubicacion().provincia().nombre())
                .switchIfEmpty(Mono.error(new GeorefException("La provincia es obligatoria")));
    }

    private Mono<Municipio> createMunicipio(GeorefUbicacionResponse response, Provincia provincia) {
        String nombreMunicipio = response.ubicacion().municipio().nombre();
        return this.municipioRepository.findByNombreAndProvincia(nombreMunicipio, provincia)
                .switchIfEmpty(this.provinciaRepository.findByNombre(provincia.getNombre())
                        .flatMap(p -> this.municipioRepository.save(Municipio.builder()
                                .nombre(DEFAULT)
                                .provincia(provincia)
                                .build())));
    }

    private Mono<Localidad> createLocalidad(GeorefUbicacionResponse response, Municipio municipio) {
        return this.localidadRepository.save(Localidad.builder().nombre(DEFAULT).municipio(municipio).build());
    }

    public Mono<Centroide> centroideMunicipio(String nombre) {
        return webClient.get()
                .uri(properties.getUrlProvincias())
                .retrieve()
                .bodyToMono(GeorefMunicipiosResponse.class)
                .map(m -> m.municipios().get(0).centroide());
    }

    public Mono<Centroide> centroideProvincia(String nombre) {
        return webClient.get()
                .uri(properties.getUrlProvincias())
                .retrieve()
                .bodyToMono(GeorefProvinciasResponse.class)
                .map(p -> p.provincias().get(0).centroide());
    }

    public Mono<Centroide> centroideLocalidad(String nombre) {
        return webClient.get()
                .uri(properties.getUrlProvincias())
                .retrieve()
                .bodyToMono(GeorefLocalidadesResponse.class)
                .map(l -> l.localidades().get(0).centroide());
    }
}