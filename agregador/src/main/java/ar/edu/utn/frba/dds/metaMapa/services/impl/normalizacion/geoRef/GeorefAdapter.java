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
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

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
                // Aumentar el buffer de memoria para respuestas grandes si fuera necesario
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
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

                // --- SOLUCIÓN AL 429: REINTENTAR CON ESPERA ---
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2)) // 3 intentos, espera inicial 2s
                        .filter(throwable -> throwable instanceof WebClientResponseException.TooManyRequests ||
                                throwable instanceof WebClientResponseException.ServiceUnavailable)
                        .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> retrySignal.failure())
                )
                // -----------------------------------------------

                .flatMap(response -> createProvincia(response)
                        .flatMap(provincia -> createMunicipio(response, provincia)
                                .flatMap(municipio -> createLocalidad(response, municipio)
                                        .map(localidad -> Ubicacion.builder()
                                                .calle(ubicacion.getCalle() != null ? ubicacion.getCalle() : DEFAULT)
                                                .latitud(latitud)
                                                .altura(ubicacion.getAltura() != null ? ubicacion.getAltura() : DEFAULT)
                                                .longitud(longitud)
                                                .localidad(localidad)
                                                .build())
                                )
                        ))
                .onErrorResume(e -> {
                    // Logueamos pero continuamos con el default para no romper el proceso masivo
                    System.err.println("[GeorefAdapter] Fallo tras reintentos: " + e.getMessage());
                    return crearUbicacionConValoresPorDefecto(ubicacion);
                });
    }

    // --- Métodos de Creación Segura (PERSISTEN EN BD) ---
    // Nota: Asegúrate de que tus repositorios usen findFirstBy... como corregimos antes

    private Mono<Pais> obtenerOCrearPaisDefault() {
        return paisRepository.findById(1L)
                .switchIfEmpty(paisRepository.findByNombre(DEFAULT)
                        .switchIfEmpty(paisRepository.save(Pais.builder().nombre(DEFAULT).build())));
    }

    private Mono<Provincia> createProvincia(GeorefUbicacionResponse response) {
        return obtenerOCrearPaisDefault()
                .flatMap(pais -> {
                    String nombreProvincia = response.ubicacion().provincia() != null ?
                            response.ubicacion().provincia().nombre() : null;

                    if (nombreProvincia == null || nombreProvincia.isBlank()) {
                        return crearProvinciaConDefault(pais);
                    }

                    // Importante: findByNombre debe ser el método seguro (findFirst) del Adapter
                    return this.provinciaRepository.findByNombre(nombreProvincia)
                            .switchIfEmpty(this.provinciaRepository.save(
                                    Provincia.builder().nombre(nombreProvincia).pais(pais).build()
                            ));
                });
    }

    private Mono<Provincia> crearProvinciaConDefault(Pais pais) {
        return this.provinciaRepository.findByNombre(DEFAULT)
                .switchIfEmpty(this.provinciaRepository.save(
                        Provincia.builder().nombre(DEFAULT).pais(pais).build()
                ));
    }

    private Mono<Municipio> createMunicipio(GeorefUbicacionResponse response, Provincia provincia) {
        String nombreMunicipio = response.ubicacion().municipio() != null ?
                response.ubicacion().municipio().nombre() : null;

        if (nombreMunicipio == null || nombreMunicipio.isBlank()) {
            return crearMunicipioConDefault(provincia);
        }

        return this.municipioRepository.findByNombreAndProvincia(nombreMunicipio, provincia)
                .switchIfEmpty(this.municipioRepository.save(
                        Municipio.builder().nombre(nombreMunicipio).provincia(provincia).build()
                ));
    }

    private Mono<Municipio> crearMunicipioConDefault(Provincia provincia) {
        return this.municipioRepository.findByNombreAndProvincia(DEFAULT, provincia)
                .switchIfEmpty(this.municipioRepository.save(
                        Municipio.builder().nombre(DEFAULT).provincia(provincia).build()
                ));
    }

    private Mono<Localidad> createLocalidad(GeorefUbicacionResponse response, Municipio municipio) {
        return crearLocalidadConDefault(municipio);
    }

    private Mono<Localidad> crearLocalidadConDefault(Municipio municipio) {
        return this.localidadRepository.findByNombreAndMunicipio(DEFAULT, municipio)
                .switchIfEmpty(this.localidadRepository.save(
                        Localidad.builder().nombre(DEFAULT).municipio(municipio).build()
                ));
    }

    private Mono<Ubicacion> crearUbicacionConValoresPorDefecto(UbicacionInputDTO ubicacion) {
        return obtenerOCrearPaisDefault()
                .flatMap(this::crearProvinciaConDefault)
                .flatMap(this::crearMunicipioConDefault)
                .flatMap(this::crearLocalidadConDefault)
                .map(localidad -> Ubicacion.builder()
                        .calle(ubicacion.getCalle())
                        .altura(ubicacion.getAltura())
                        .latitud(ubicacion.getLat())
                        .longitud(ubicacion.getLon())
                        .localidad(localidad)
                        .build());
    }

    // --- Métodos de búsqueda de centroides (Sin cambios en lógica, solo estructura) ---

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