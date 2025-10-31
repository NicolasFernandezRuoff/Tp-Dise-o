package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class GeorefAdapter {

    private final WebClient webClient;
    private final GeorefProperty properties;
    private final ILocalidadRepository localidadRepository;
    private final IProvinciaRepository provinciaRepository;
    private final IMunicipioRepository municipioRepository;
    private final IPaisRepository paisRepository;

    private static final String DEFAULT = "DESCONOCIDO";
    private static final String DEFAULT_PAIS = "Argentina";
    private static final Duration GEOREF_TIMEOUT = Duration.ofSeconds(5);

    public GeorefAdapter(GeorefProperty properties,
                         ILocalidadRepository localidadRepository,
                         IProvinciaRepository provinciaRepository,
                         IMunicipioRepository municipioRepository,
                         IPaisRepository paisRepository) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
        this.localidadRepository = localidadRepository;
        this.provinciaRepository = provinciaRepository;
        this.municipioRepository = municipioRepository;
        this.paisRepository = paisRepository;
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
                .timeout(GEOREF_TIMEOUT)
                .onErrorResume(e -> {
                    System.err.println("[GeorefAdapter] Error al llamar a GeoRef: " + e.getMessage());
                    return Mono.empty();
                })
                .flatMap(response -> {
                    if (response == null || response.ubicacion() == null) {
                        System.err.println("[GeorefAdapter] No se obtuvo respuesta de GeoRef, usando valores por defecto");
                        return createUbicacionDefault(latitud, longitud, ubicacion.getCalleYAltura());
                    }
                    return createUbicacionFromGeoref(response, latitud, longitud, ubicacion.getCalleYAltura());
                })
                .switchIfEmpty(Mono.defer(() -> {
                    System.err.println("[GeorefAdapter] Respuesta vacía de GeoRef, usando valores por defecto");
                    return createUbicacionDefault(latitud, longitud, ubicacion.getCalleYAltura());
                }));
    }


    private Mono<Ubicacion> createUbicacionFromGeoref(GeorefUbicacionResponse response, String latitud, String longitud, String calleAltura) {
        // Obtener nombre de provincia de la API, o usar "Sin Provincia" si no viene
        String nombreProvincia = (response.ubicacion().provincia() != null && response.ubicacion().provincia().nombre() != null)
                ? response.ubicacion().provincia().nombre()
                : "Sin Provincia";

        // Obtener nombre de municipio de la API, o usar "Sin Municipio" si no viene
        String nombreMunicipio = (response.ubicacion().municipio() != null && response.ubicacion().municipio().nombre() != null)
                ? response.ubicacion().municipio().nombre()
                : "Sin Municipio";

        System.out.println("[GeorefAdapter] Ubicación obtenida de API - Provincia: " + nombreProvincia + ", Municipio: " + nombreMunicipio);

        // Buscar el país por defecto en la base de datos, si no existe crearlo
        return this.paisRepository.findByNombre(DEFAULT_PAIS)
                .switchIfEmpty(Mono.defer(() -> 
                    this.paisRepository.save(Pais.builder()
                            .nombre(DEFAULT_PAIS)
                            .build())
                ))
                .flatMap(pais -> this.provinciaRepository.findByNombre(nombreProvincia)
                .switchIfEmpty(Mono.defer(() ->
                        this.provinciaRepository.save(Provincia.builder()
                                .nombre(nombreProvincia)
                                .pais(pais)
                                .build())
                ))
                .flatMap(provincia ->
                        this.municipioRepository.findByNombreAndProvincia(nombreMunicipio, provincia)
                                .switchIfEmpty(Mono.defer(() ->
                                        this.municipioRepository.save(Municipio.builder()
                                                .nombre(nombreMunicipio)
                                                .provincia(provincia)
                                                .build())
                                ))
                                .flatMap(municipio ->
                                        // La API de Georef NO retorna localidad correctamente, siempre usamos "Sin Localidad"
                                        this.localidadRepository.findByNombreAndMunicipio("Sin Localidad", municipio)
                                                .switchIfEmpty(Mono.defer(() ->
                                                        this.localidadRepository.save(Localidad.builder()
                                                                .nombre("Sin Localidad")
                                                                .municipio(municipio)
                                                                .build())
                                                ))
                                                .map(localidad -> Ubicacion.builder()
                                                        .calleAltura(calleAltura != null ? calleAltura : DEFAULT)
                                                        .latitud(latitud)
                                                        .longitud(longitud)
                                                        .localidad(localidad)
                                                        .build())
                                )
                )
                );
    }

    private Mono<Ubicacion> createUbicacionDefault(String latitud, String longitud, String calleAltura) {
        // Buscar el país por defecto en la base de datos, si no existe crearlo
        return this.paisRepository.findByNombre(DEFAULT_PAIS)
                .switchIfEmpty(Mono.defer(() -> 
                    this.paisRepository.save(Pais.builder()
                            .nombre(DEFAULT_PAIS)
                            .build())
                ))
                .flatMap(pais -> this.provinciaRepository.findByNombre("Sin Provincia")
                .switchIfEmpty(Mono.defer(() -> 
                    this.provinciaRepository.save(Provincia.builder()
                            .nombre("Sin Provincia")
                            .pais(pais)
                            .build())
                ))
                .flatMap(provincia -> 
                    this.municipioRepository.findByNombreAndProvincia("Sin Municipio", provincia)
                            .switchIfEmpty(Mono.defer(() -> 
                                this.municipioRepository.save(Municipio.builder()
                                        .nombre("Sin Municipio")
                                        .provincia(provincia)
                                        .build())
                            ))
                            .flatMap(municipio -> 
                                this.localidadRepository.findByNombreAndMunicipio("Sin Localidad", municipio)
                                        .switchIfEmpty(Mono.defer(() -> 
                                            this.localidadRepository.save(Localidad.builder()
                                                    .nombre("Sin Localidad")
                                                    .municipio(municipio)
                                                    .build())
                                        ))
                                        .map(localidad -> Ubicacion.builder()
                                                .calleAltura(calleAltura != null ? calleAltura : DEFAULT)
                                                .latitud(latitud)
                                                .longitud(longitud)
                                                .localidad(localidad)
                                                .build())
                            )
                )
                );
    }

    public Mono<Centroide> centroideMunicipio(String nombre) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlMunicipios())
                        .queryParam("nombre", nombre)
                        .queryParam("max", 1)
                        .build())
                .retrieve()
                .bodyToMono(GeorefMunicipiosResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .map(m -> m.municipios().get(0).centroide());
    }

    public Mono<Centroide> centroideProvincia(String nombre) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlProvincias())
                        .queryParam("nombre", nombre)
                        .queryParam("max", 1)
                        .build())
                .retrieve()
                .bodyToMono(GeorefProvinciasResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .map(p -> p.provincias().get(0).centroide());
    }

    public Mono<Centroide> centroideLocalidad(String nombre) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.getUrlLocalidades())
                        .queryParam("nombre", nombre)
                        .queryParam("max", 1)
                        .build())
                .retrieve()
                .bodyToMono(GeorefLocalidadesResponse.class)
                .timeout(GEOREF_TIMEOUT)
                .map(l -> l.localidades().get(0).centroide());
    }
}