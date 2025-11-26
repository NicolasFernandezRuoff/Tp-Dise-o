package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.LocalidadInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.MunicipioInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.Centroide;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeoCacheService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Component
public class UbicacionNormalizer {
    private static final Logger logger = LoggerFactory.getLogger(UbicacionNormalizer.class);

    private final IPaisRepository paisRepository;
    private final IProvinciaRepository provinciaRepository;
    private final IMunicipioRepository municipioRepository;
    private final ILocalidadRepository localidadRepository;
    private final GeoCacheService geoCacheService;
    private final GeorefAdapter georefAdapter;

    private final String DEFAULT = "DESCONOCIDO";

    private final Mono<Pais> paisDefaultCache;

    public UbicacionNormalizer(IPaisRepository paisRepository,
                               IProvinciaRepository provinciaRepository,
                               IMunicipioRepository municipioRepository,
                               ILocalidadRepository localidadRepository,
                               GeorefAdapter georefAdapter,
                               GeoCacheService geoCacheService) {
        this.paisRepository = paisRepository;
        this.provinciaRepository = provinciaRepository;
        this.municipioRepository = municipioRepository;
        this.localidadRepository = localidadRepository;
        this.georefAdapter = georefAdapter;
        this.geoCacheService = geoCacheService;

        // Precargar el país default
        this.paisDefaultCache = obtenerOCrearPaisDefault().cache();
    }

    public Mono<Ubicacion> normalizarUbicacion(HechoInputDTO hechoInputDTO) {
        UbicacionInputDTO ubiInputDTO = hechoInputDTO.getUbicacion();

        // Solo tiene lat y long --> caso de csv o proxy catedra
        if (this.tieneLatLon(ubiInputDTO)) {
            if (tieneLocalidad(ubiInputDTO))
                return this.armarUbicacionPorLocalidad(ubiInputDTO);

            // GeorefAdapter ahora garantiza persistencia
            return georefAdapter.locationNormalizer(ubiInputDTO)
                    .onErrorResume(error -> {
                        logger.warn("[UbicacionNormalizer] Error en GeoRef API, usando valores por defecto: {}", error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        }

        // Casos sin coordenadas
        if (this.tieneLocalidad(ubiInputDTO))
            return this.crearUbicacionConLocalidad(ubiInputDTO.getLocalidad())
                    .onErrorResume(error -> {
                        logger.warn("[UbicacionNormalizer] Error obteniendo localidad de GeoRef, usando valores por defecto: {}", error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        else if (this.tieneMunicipio(ubiInputDTO))
            return this.crearUbicacionConMunicipio(ubiInputDTO.getLocalidad().getMunicipio())
                    .onErrorResume(error -> {
                        logger.warn("[UbicacionNormalizer] Error obteniendo municipio de GeoRef, usando valores por defecto: {}", error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        else if (this.tieneProvincia(ubiInputDTO))
            return this.crearUbicacionConProvincia(ubiInputDTO.getLocalidad().getMunicipio().getProvincia())
                    .onErrorResume(error -> {
                        logger.warn("[UbicacionNormalizer] Error obteniendo provincia de GeoRef, usando valores por defecto: {}", error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        else
            return Mono.error(new CampoObligatorioException(
                    "La ubicación para el Hecho: " + hechoInputDTO.getIdHechoExterno() +
                            " de origen: " + hechoInputDTO.getOrigen() + " no existe. Se descarta"));
    }

    // --- Flujo 1: Armado manual por datos parciales ---
    private Mono<Ubicacion> armarUbicacionPorLocalidad(UbicacionInputDTO ubiInputDTO) {
        String nombreLocalidad = ubiInputDTO.getLocalidad().getNombre();
        String nombreMunicipio = tieneMunicipio(ubiInputDTO) ?
                ubiInputDTO.getLocalidad().getMunicipio().getNombre() : null;
        String nombreProvincia = tieneProvincia(ubiInputDTO) ?
                ubiInputDTO.getLocalidad().getMunicipio().getProvincia().getNombre() : null;

        return obtainingFullChainPersisted(nombreLocalidad, nombreMunicipio, nombreProvincia)
                .map(localidad -> Ubicacion.builder()
                        .calle(Optional.ofNullable(ubiInputDTO.getCalle()).orElse(DEFAULT))
                        .altura(Optional.ofNullable(ubiInputDTO.getAltura()).orElse(DEFAULT))
                        .latitud(ubiInputDTO.getLat())
                        .longitud(ubiInputDTO.getLon())
                        .localidad(localidad)
                        .build()
                )
                .onErrorResume(error -> {
                    logger.warn("[UbicacionNormalizer] Error normalizando por localidad, usando valores parciales: {}", error.getMessage());
                    return crearUbicacionConValoresParciales(ubiInputDTO, nombreProvincia, nombreMunicipio, nombreLocalidad);
                });
    }

    // --- Flujo 2: Armado desde GeoRef ---
    private Mono<Ubicacion> crearUbicacionSegun(String nombreLocalidad,
                                                String nombreMunicipio,
                                                String nombreProvincia,
                                                Centroide centroide) {
        return obtainingFullChainPersisted(nombreLocalidad, nombreMunicipio, nombreProvincia)
                .map(localidad -> Ubicacion.builder()
                        .localidad(localidad)
                        .latitud(String.valueOf(centroide.lat()))
                        .longitud(String.valueOf(centroide.lon()))
                        .build());
    }

    private Mono<Localidad> obtainingFullChainPersisted(String nombreLocalidad, String nombreMunicipio, String nombreProvincia) {
        return paisDefaultCache
                .flatMap(pais -> persistirProvinciaConCache(nombreProvincia, pais))
                .flatMap(provincia -> persistirMunicipioConCache(nombreMunicipio, provincia))
                .flatMap(municipio -> persistirLocalidadConCache(nombreLocalidad, municipio));
    }

    // --- MÉTODOS OPTIMIZADOS CON CACHE ---

    private Mono<Provincia> persistirProvinciaConCache(String nombre, Pais pais) {
        String nombreFinal = (nombre != null && !nombre.trim().isEmpty() && !nombre.equals("-"))
                ? nombre : DEFAULT;

        return geoCacheService.getProvincia(nombreFinal, pais)
                .flatMap(provincia ->
                        provincia.getId() == null ?
                                provinciaRepository.save(provincia) :
                                Mono.just(provincia)
                );
    }

    private Mono<Municipio> persistirMunicipioConCache(String nombre, Provincia provincia) {
        String nombreFinal = (nombre != null && !nombre.trim().isEmpty() && !nombre.equals("-"))
                ? nombre : DEFAULT;

        return geoCacheService.getMunicipio(nombreFinal, provincia)
                .flatMap(municipio ->
                        municipio.getId() == null ?
                                municipioRepository.save(municipio) :
                                Mono.just(municipio)
                );
    }

    private Mono<Localidad> persistirLocalidadConCache(String nombre, Municipio municipio) {
        String nombreFinal = (nombre != null && !nombre.trim().isEmpty() && !nombre.equals("-"))
                ? nombre : DEFAULT;

        return geoCacheService.getLocalidad(nombreFinal, municipio)
                .flatMap(localidad ->
                        localidad.getId() == null ?
                                localidadRepository.save(localidad) :
                                Mono.just(localidad)
                );
    }

    // --- Resto de helpers de entrada ---

    private Mono<Ubicacion> crearUbicacionConLocalidad(LocalidadInputDTO localidadInputDTO) {
        String localidad = localidadInputDTO.getNombre();
        return this.georefAdapter.centroideLocalidad(localidad).flatMap(
                c -> crearUbicacionSegun(localidad, DEFAULT, DEFAULT, c));
    }

    private Mono<Ubicacion> crearUbicacionConMunicipio(MunicipioInputDTO municipioInputDTO) {
        String municipio = municipioInputDTO.getNombre();
        return this.georefAdapter.centroideMunicipio(municipio).flatMap(
                c -> crearUbicacionSegun(DEFAULT, municipio, DEFAULT, c));
    }

    private Mono<Ubicacion> crearUbicacionConProvincia(ProvinciaInputDTO provinciaInputDTO) {
        String provincia = provinciaInputDTO.getNombre();
        return this.georefAdapter.centroideProvincia(provincia).flatMap(
                c -> crearUbicacionSegun(DEFAULT, DEFAULT, provincia, c));
    }

    // --- Flujo 3: Fallback Parcial ---
    private Mono<Ubicacion> crearUbicacionConValoresParciales(UbicacionInputDTO ubiInputDTO,
                                                              String nombreProvincia,
                                                              String nombreMunicipio,
                                                              String nombreLocalidad) {
        String provinciaFinal = (nombreProvincia != null && !nombreProvincia.trim().isEmpty() && !nombreProvincia.equals("-"))
                ? nombreProvincia : DEFAULT;
        String municipioFinal = (nombreMunicipio != null && !nombreMunicipio.trim().isEmpty() && !nombreMunicipio.equals("-"))
                ? nombreMunicipio : DEFAULT;
        String localidadFinal = (nombreLocalidad != null && !nombreLocalidad.trim().isEmpty() && !nombreLocalidad.equals("-"))
                ? nombreLocalidad : DEFAULT;

        return obtainingFullChainPersisted(localidadFinal, municipioFinal, provinciaFinal)
                .map(localidad -> Ubicacion.builder()
                        .calle(Optional.ofNullable(ubiInputDTO.getCalle()).orElse(DEFAULT))
                        .latitud(ubiInputDTO.getLat())
                        .longitud(ubiInputDTO.getLon())
                        .localidad(localidad)
                        .altura(Optional.ofNullable(ubiInputDTO.getAltura()).orElse(DEFAULT))
                        .build()
                )
                .onErrorResume(error -> {
                    logger.warn("Fallo GeoRef. Descartando hecho para mantener calidad de datos.");
                    return Mono.empty(); // <--- Esto hace que el Hecho desaparezca del flujo y NO se guarde
                });
    }

    // --- Flujo 4: Fallback Total (Todo Desconocido) ---
    private Mono<Ubicacion> crearUbicacionConValoresPorDefecto(UbicacionInputDTO ubiInputDTO) {
        return obtainingFullChainPersisted(DEFAULT, DEFAULT, DEFAULT)
                .map(localidad -> Ubicacion.builder()
                        .calle(Optional.ofNullable(ubiInputDTO.getCalle()).orElse(DEFAULT))
                        .altura(Optional.ofNullable(ubiInputDTO.getAltura()).orElse(DEFAULT))
                        .latitud(ubiInputDTO.getLat())
                        .longitud(ubiInputDTO.getLon())
                        .localidad(localidad)
                        .build());
    }

    // --- Helpers de Persistencia Explícita para Defaults ---

    private Mono<Pais> obtenerOCrearPaisDefault() {
        return paisRepository.findById(1L)
                .switchIfEmpty(paisRepository.findByNombre(DEFAULT))
                .switchIfEmpty(paisRepository.save(Pais.builder().nombre(DEFAULT).build()));
    }

    // --- Checkers simples ---
    private boolean tieneLocalidad(UbicacionInputDTO ubiInputDTO) {
        return ubiInputDTO.getLocalidad() != null && ubiInputDTO.getLocalidad().getNombre() != null;
    }

    private boolean tieneMunicipio(UbicacionInputDTO ubiInputDTO) {
        return ubiInputDTO.getLocalidad() != null &&
                ubiInputDTO.getLocalidad().getMunicipio() != null &&
                ubiInputDTO.getLocalidad().getMunicipio().getNombre() != null;
    }

    private boolean tieneProvincia(UbicacionInputDTO ubiInputDTO) {
        return ubiInputDTO.getLocalidad() != null &&
                ubiInputDTO.getLocalidad().getMunicipio() != null &&
                ubiInputDTO.getLocalidad().getMunicipio().getProvincia() != null &&
                ubiInputDTO.getLocalidad().getMunicipio().getProvincia().getNombre() != null;
    }

    private boolean tieneLatLon(UbicacionInputDTO ubiInputDTO) {
        return ubiInputDTO.getLat() != null && ubiInputDTO.getLon() != null;
    }
}