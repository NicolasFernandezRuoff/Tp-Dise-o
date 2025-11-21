package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.LocalidadInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.MunicipioInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.Centroide;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.normalizadoresUbicacion.LocalidadNormalizer;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.normalizadoresUbicacion.MunicipioNormalizer;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.normalizadoresUbicacion.ProvinciaNormalizer;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Component
public class UbicacionNormalizer {
    private final MunicipioNormalizer municipioNormalizer;
    private final ProvinciaNormalizer provinciaNormalizer;
    private final LocalidadNormalizer localidadNormalizer;
    private final IPaisRepository paisRepository;
    private final GeorefAdapter georefAdapter;
    private final String DEFAULT = "DESCONOCIDO";

    public UbicacionNormalizer(MunicipioNormalizer municipioNormalizer,
                               ProvinciaNormalizer provinciaNormalizer,
                               LocalidadNormalizer localidadNormalizer,
                               IPaisRepository paisRepository,
                               GeorefAdapter georefAdapter) {
        this.municipioNormalizer = municipioNormalizer;
        this.provinciaNormalizer = provinciaNormalizer;
        this.localidadNormalizer = localidadNormalizer;
        this.paisRepository = paisRepository;
        this.georefAdapter = georefAdapter;
    }

    public Mono<Ubicacion> normalizarUbicacion(HechoInputDTO hechoInputDTO) {
        UbicacionInputDTO ubiInputDTO = hechoInputDTO.getUbicacion();

        // Solo tiene lat y long --> caso de csv o proxy catedra
        if (this.tieneLatLon(ubiInputDTO)) {
            if (tieneLocalidad(ubiInputDTO))
                return this.armarUbicacionPorLocalidad(ubiInputDTO);

            // Intentar con GeoRef, pero si falla usar valores por defecto
            return georefAdapter.locationNormalizer(ubiInputDTO)
                    .onErrorResume(error -> {
                        System.err.println("[UbicacionNormalizer] Error en GeoRef API, usando valores por defecto: " + error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        }
        
        // Casos sin coordenadas: intentar con GeoRef y si falla usar valores por defecto
        if (this.tieneLocalidad(ubiInputDTO))
            return this.crearUbicacionConLocalidad(ubiInputDTO.getLocalidad())
                    .onErrorResume(error -> {
                        System.err.println("[UbicacionNormalizer] Error obteniendo localidad de GeoRef, usando valores por defecto: " + error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        else if (this.tieneMunicipio(ubiInputDTO))
            return this.crearUbicacionConMunicipio(ubiInputDTO.getLocalidad().getMunicipio())
                    .onErrorResume(error -> {
                        System.err.println("[UbicacionNormalizer] Error obteniendo municipio de GeoRef, usando valores por defecto: " + error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        else if (this.tieneProvincia(ubiInputDTO))
            return this.crearUbicacionConProvincia(ubiInputDTO.getLocalidad().getMunicipio().getProvincia())
                    .onErrorResume(error -> {
                        System.err.println("[UbicacionNormalizer] Error obteniendo provincia de GeoRef, usando valores por defecto: " + error.getMessage());
                        return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                    });
        else
            return Mono.error(new CampoObligatorioException(
                    "La ubicación para el Hecho: " + hechoInputDTO.getIdHechoExterno() +
                            " de origen: " + hechoInputDTO.getOrigen() + " no existe. Se descarta"));
    }

    private Mono<Ubicacion> armarUbicacionPorLocalidad(UbicacionInputDTO ubiInputDTO) {
        String nombreLocalidad = ubiInputDTO.getLocalidad().getNombre();
        String nombreMunicipio = tieneMunicipio(ubiInputDTO) ?
                ubiInputDTO.getLocalidad().getMunicipio().getNombre() : null;
        String nombreProvincia = tieneProvincia(ubiInputDTO) ?
                ubiInputDTO.getLocalidad().getMunicipio().getProvincia().getNombre() : null;

        // Flujo en cadena: Provincia → Municipio → Localidad
        return this.paisRepository.findById(1L)
                .flatMap(pais ->
                        provinciaNormalizer.obtenerProvincia(nombreProvincia, pais)
                                .flatMap(provincia ->
                                        municipioNormalizer.obtenerMunicipio(nombreMunicipio, provincia)
                                                .flatMap(municipio ->
                                                        localidadNormalizer.obtenerLocalidad(nombreLocalidad, municipio)
                                                                .map(localidad -> Ubicacion.builder()
                                                                        .calleAltura(Optional.ofNullable(
                                                                                ubiInputDTO.getCalleYAltura()).orElse(DEFAULT))
                                                                        .latitud(ubiInputDTO.getLat())
                                                                        .longitud(ubiInputDTO.getLon())
                                                                        .localidad(localidad)
                                                                        .build()
                                                                )
                                                )
                                ))
                    .onErrorResume(error -> {
                        System.err.println("[UbicacionNormalizer] Error normalizando por localidad, usando valores parciales: " + error.getMessage());
                        // Preservar los valores encontrados y usar DEFAULT solo para los que faltan
                        return crearUbicacionConValoresParciales(ubiInputDTO, nombreProvincia, nombreMunicipio, nombreLocalidad);
                    })
                    .switchIfEmpty(Mono.defer(() -> {
                        System.err.println("No se pudo normalizar la ubicación completa, creando ubicación con valores parciales");
                        // Preservar los valores encontrados y usar DEFAULT solo para los que faltan
                        return crearUbicacionConValoresParciales(ubiInputDTO, nombreProvincia, nombreMunicipio, nombreLocalidad);
                    }))
                .switchIfEmpty(Mono.defer(() -> {
                    System.err.println("[UbicacionNormalizer] País con ID 1 no encontrado en armarUbicacionPorLocalidad, usando valores parciales");
                    return crearUbicacionConValoresParciales(ubiInputDTO, nombreProvincia, nombreMunicipio, nombreLocalidad);
                }))
                ;
    }

    private boolean tieneLocalidad(UbicacionInputDTO ubiInputDTO) {
        return ubiInputDTO.getLocalidad() != null &&
                ubiInputDTO.getLocalidad().getNombre() != null;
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

    // ToDo: delegar y arreglar que se busque a la bdd
    private Ubicacion crearUbicacionSegun(String nombreLocalidad,
                                          String nombreMunicipio,
                                          String nombreProvincia,
                                          Centroide centroide) {
        Pais pais = Pais.builder()
                .nombre(DEFAULT)
                .build();
        
        Provincia provincia = Provincia.builder()
                .nombre(nombreProvincia)
                .pais(pais)
                .build();

        Municipio municipio = Municipio.builder()
                .nombre(nombreMunicipio)
                .provincia(provincia)
                .build();

        Localidad localidad = Localidad.builder()
                .nombre(nombreLocalidad)
                .municipio(municipio)
                .build();

        return Ubicacion.builder()
                .latitud(String.valueOf(centroide.lat()))
                .longitud(String.valueOf(centroide.lon()))
                .localidad(localidad)
                .build();
    }

    private Mono<Ubicacion> crearUbicacionConLocalidad(LocalidadInputDTO localidadInputDTO) {
        String localidad = localidadInputDTO.getNombre();
        return this.georefAdapter.centroideLocalidad(localidad).map(
                c -> crearUbicacionSegun(localidad, DEFAULT, DEFAULT, c));
    }

    private Mono<Ubicacion> crearUbicacionConMunicipio(MunicipioInputDTO municipioInputDTO) {
        String municipio = municipioInputDTO.getNombre();
        return this.georefAdapter.centroideMunicipio(municipio).map(
                c -> crearUbicacionSegun(DEFAULT, municipio, DEFAULT, c));
    }

    private Mono<Ubicacion> crearUbicacionConProvincia(ProvinciaInputDTO provinciaInputDTO) {
        String provincia = provinciaInputDTO.getNombre();
        return this.georefAdapter.centroideProvincia(provincia).map(
                c -> crearUbicacionSegun(DEFAULT, DEFAULT, provincia, c));
    }

    /**
     * Crea una ubicación preservando los valores encontrados y usando DEFAULT solo para los que faltan.
     */
    private Mono<Ubicacion> crearUbicacionConValoresParciales(UbicacionInputDTO ubiInputDTO, 
                                                               String nombreProvincia, 
                                                               String nombreMunicipio, 
                                                               String nombreLocalidad) {
        // Usar DEFAULT solo para los valores que son null o vacíos
        String provinciaFinal = (nombreProvincia != null && !nombreProvincia.trim().isEmpty() && !nombreProvincia.equals("-")) 
                ? nombreProvincia : null;
        String municipioFinal = (nombreMunicipio != null && !nombreMunicipio.trim().isEmpty() && !nombreMunicipio.equals("-")) 
                ? nombreMunicipio : null;
        String localidadFinal = (nombreLocalidad != null && !nombreLocalidad.trim().isEmpty() && !nombreLocalidad.equals("-")) 
                ? nombreLocalidad : DEFAULT;

        return this.paisRepository.findById(1L)
                .flatMap(pais ->
                        provinciaNormalizer.obtenerProvincia(provinciaFinal, pais)
                                .flatMap(provincia ->
                                        municipioNormalizer.obtenerMunicipio(municipioFinal != null ? municipioFinal : DEFAULT, provincia)
                                                .flatMap(municipio ->
                                                        localidadNormalizer.obtenerLocalidad(localidadFinal, municipio)
                                                                .map(localidad -> Ubicacion.builder()
                                                                        .calleAltura(Optional.ofNullable(ubiInputDTO.getCalleYAltura()).orElse(DEFAULT))
                                                                        .latitud(ubiInputDTO.getLat())
                                                                        .longitud(ubiInputDTO.getLon())
                                                                        .localidad(localidad)
                                                                        .build()
                                                                )
                                                )
                                ))
                .onErrorResume(error -> {
                    System.err.println("[UbicacionNormalizer] Error creando ubicación con valores parciales: " + error.getMessage());
                    return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    System.err.println("[UbicacionNormalizer] No se pudo crear ubicación con valores parciales, usando valores por defecto");
                    return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                }))
                .switchIfEmpty(Mono.defer(() -> {
                    System.err.println("[UbicacionNormalizer] País con ID 1 no encontrado en crearUbicacionConValoresParciales, usando valores por defecto");
                    return crearUbicacionConValoresPorDefecto(ubiInputDTO);
                }));
    }

    /**
     * Crea una ubicación completamente con valores por defecto (DESCONOCIDO) cuando no se encontró nada.
     * Solo se usa cuando realmente no hay información disponible.
     */
    private Mono<Ubicacion> crearUbicacionConValoresPorDefecto(UbicacionInputDTO ubiInputDTO) {
        // Usar los normalizadores para obtener o crear las entidades "DESCONOCIDO" de manera persistida
        return this.paisRepository.findById(1L)
                .flatMap(pais ->
                        provinciaNormalizer.obtenerProvincia(null, pais) // null para usar DEFAULT
                                .flatMap(provincia ->
                                        municipioNormalizer.obtenerMunicipio(DEFAULT, provincia)
                                                .flatMap(municipio ->
                                                        localidadNormalizer.obtenerLocalidad(DEFAULT, municipio)
                                                                .map(localidad -> Ubicacion.builder()
                                                                        .calleAltura(Optional.ofNullable(ubiInputDTO.getCalleYAltura()).orElse(DEFAULT))
                                                                        .latitud(ubiInputDTO.getLat())
                                                                        .longitud(ubiInputDTO.getLon())
                                                                        .localidad(localidad)
                                                                        .build()
                                                                )
                                                )
                                ))
                .onErrorResume(error -> {
                    System.err.println("[UbicacionNormalizer] Error creando ubicación con valores por defecto: " + error.getMessage());
                    // Fallback: crear entidades transitorias (se persistirán en cascada si hay cascade configurado)
                    Pais pais = Pais.builder().nombre(DEFAULT).build();
                    Provincia provincia = Provincia.builder().nombre(DEFAULT).pais(pais).build();
                    Municipio municipio = Municipio.builder().nombre(DEFAULT).provincia(provincia).build();
                    Localidad localidad = Localidad.builder().nombre(DEFAULT).municipio(municipio).build();
                    return Mono.just(Ubicacion.builder()
                            .calleAltura(Optional.ofNullable(ubiInputDTO.getCalleYAltura()).orElse(DEFAULT))
                            .latitud(ubiInputDTO.getLat())
                            .longitud(ubiInputDTO.getLon())
                            .localidad(localidad)
                            .build());
                })
                .switchIfEmpty(Mono.defer(() -> {
                    System.err.println("[UbicacionNormalizer] No se pudo crear ubicación con valores por defecto usando normalizadores, creando entidades transitorias");
                    // Fallback final: crear entidades transitorias (se persistirán en cascada si hay cascade configurado)
                    Pais pais = Pais.builder().nombre(DEFAULT).build();
                    Provincia provincia = Provincia.builder().nombre(DEFAULT).pais(pais).build();
                    Municipio municipio = Municipio.builder().nombre(DEFAULT).provincia(provincia).build();
                    Localidad localidad = Localidad.builder().nombre(DEFAULT).municipio(municipio).build();
                    return Mono.just(Ubicacion.builder()
                            .calleAltura(Optional.ofNullable(ubiInputDTO.getCalleYAltura()).orElse(DEFAULT))
                            .latitud(ubiInputDTO.getLat())
                            .longitud(ubiInputDTO.getLon())
                            .localidad(localidad)
                            .build());
                }));
    }

}