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
    private static final Duration GEOREF_TIMEOUT = Duration.ofSeconds(10);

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
                .flatMap(response -> {
                    return createProvincia(response)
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
                })
                .onErrorResume(e -> {
                    System.err.println("[GeorefAdapter] Error al llamar a GeoRef o procesar respuesta: " + e.getMessage());
                    System.err.println("[GeorefAdapter] Creando ubicación con valores por defecto");
                    return crearUbicacionConValoresPorDefecto(ubicacion);
                });
    }

    private Mono<Provincia> createProvincia(GeorefUbicacionResponse response) {
        return this.paisRepository.findById(1L)
                .flatMap(pais -> {
                    String nombreProvincia = response.ubicacion().provincia() != null ? 
                            response.ubicacion().provincia().nombre() : null;
                    
                    if (nombreProvincia == null || nombreProvincia.isBlank()) {
                        return this.provinciaRepository.findByNombre(DEFAULT)
                                .switchIfEmpty(crearProvinciaConDefault(pais));
                    }
                    
                    return this.provinciaRepository.findByNombre(nombreProvincia)
                            .switchIfEmpty(this.provinciaRepository.findByNombre(DEFAULT)
                                    .switchIfEmpty(crearProvinciaConDefault(pais)));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    // Si no existe el país con ID 1, crear uno por defecto
                    Pais paisDefault = Pais.builder().nombre(DEFAULT).build();
                    return crearProvinciaConDefault(paisDefault);
                }));
    }

    private Mono<Provincia> crearProvinciaConDefault(Pais pais) {
        return Mono.just(Provincia.builder()
                .nombre(DEFAULT)
                .pais(pais)
                .build());
    }

    private Mono<Municipio> createMunicipio(GeorefUbicacionResponse response, Provincia provincia) {
        String nombreMunicipio = response.ubicacion().municipio() != null ? 
                response.ubicacion().municipio().nombre() : null;
        
        if (nombreMunicipio == null || nombreMunicipio.isBlank()) {
            return crearMunicipioConDefault(provincia);
        }
        
        return this.municipioRepository.findByNombreAndProvincia(nombreMunicipio, provincia)
                .switchIfEmpty(crearMunicipioConDefault(provincia));
    }

    private Mono<Municipio> crearMunicipioConDefault(Provincia provincia) {
        return Mono.just(Municipio.builder()
                .nombre(DEFAULT)
                .provincia(provincia)
                .build());
    }

    private Mono<Localidad> createLocalidad(GeorefUbicacionResponse response, Municipio municipio) {
        return Mono.just(Localidad.builder()
                .nombre(DEFAULT)
                .municipio(municipio)
                .build());
    }

    private Mono<Ubicacion> crearUbicacionConValoresPorDefecto(UbicacionInputDTO ubicacion) {
        Pais pais = Pais.builder()
                .nombre(DEFAULT)
                .build();
        
        Provincia provincia = Provincia.builder()
                .nombre(DEFAULT)
                .pais(pais)
                .build();
        
        Municipio municipio = Municipio.builder()
                .nombre(DEFAULT)
                .provincia(provincia)
                .build();
        
        Localidad localidad = Localidad.builder()
                .nombre(DEFAULT)
                .municipio(municipio)
                .build();
        
        return Mono.just(Ubicacion.builder()
                .calleAltura(ubicacion.getCalleYAltura() != null ? ubicacion.getCalleYAltura() : DEFAULT)
                .latitud(ubicacion.getLat())
                .longitud(ubicacion.getLon())
                .localidad(localidad)
                .build());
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