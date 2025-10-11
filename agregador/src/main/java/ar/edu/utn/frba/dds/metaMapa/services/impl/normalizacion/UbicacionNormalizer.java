package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.LocalidadNotFound;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.LocalidadInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.MunicipioInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.Centroide;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class UbicacionNormalizer {
    private final IMunicipioRepository municipioRepository;
    private final IProvinciaRepository provinciaRepository;
    private final ILocalidadRepository localidadRepository;
    private final GeorefAdapter georefAdapter;
    private final String defaultPais = "Argentina";
    private final String DEFAULT = "DESCONOCIDO";

    public UbicacionNormalizer(IMunicipioRepository municipioRepository,
                               IProvinciaRepository provinciaRepository,
                               ILocalidadRepository localidadRepository,
                               GeorefAdapter georefAdapter) {
        this.municipioRepository = municipioRepository;
        this.provinciaRepository = provinciaRepository;
        this.localidadRepository = localidadRepository;
        this.georefAdapter = georefAdapter;
    }

    public Mono<Ubicacion> normalizarUbicacion(UbicacionInputDTO ubiInputDTO) {
        // Solo tiene lat y long --> caso de csv o proxy catedra
        if (this.tieneLatLon(ubiInputDTO)) {
            if (tieneLocalidad(ubiInputDTO)) {
                return this.buscarUbicacionPorLocaliadad(ubiInputDTO);
            }
            Mono<Ubicacion> ubi = georefAdapter.locationNormalizer(ubiInputDTO);
            return ubi.map(u -> {
                u.setCalleAltura(ubiInputDTO.getCalleYAltura() != null ? ubiInputDTO.getCalleYAltura() : "DESCONOCIDO");
                return u;
            });
        }
        if (this.tieneLocalidad(ubiInputDTO)) {
            return this.CrearUbicacionConLocalidad(ubiInputDTO.getLocalidad());
        }
        if (this.tieneMunicipio(ubiInputDTO)) {
            return this.CrearUbicacionConMunicipio(ubiInputDTO.getLocalidad().getMunicipio());
        }
        if (this.tieneProvincia(ubiInputDTO)) {
            return this.CrearUbicacionConProvincia(ubiInputDTO.getLocalidad().getMunicipio().getProvincia());
        }

    }

    private boolean tieneLocalidad(UbicacionInputDTO ubiInputDTO) {
        if (ubiInputDTO.getLocalidad() != null)
            return ubiInputDTO.getLocalidad().getNombre() != null;
        return false;
    }

    private boolean tieneMunicipio(UbicacionInputDTO ubiInputDTO) {
        if (ubiInputDTO.getLocalidad().getMunicipio() != null)
            return ubiInputDTO.getLocalidad().getMunicipio().getNombre() != null;
        return false;
    }

    private boolean tieneProvincia(UbicacionInputDTO ubiInputDTO) {
        if (ubiInputDTO.getLocalidad().getMunicipio().getProvincia() != null)
            return ubiInputDTO.getLocalidad().getMunicipio().getProvincia().getNombre() != null;
        return false;
    }

    private boolean tieneLatLon(UbicacionInputDTO ubiInputDTO) {
        return ubiInputDTO.getLat() != null && ubiInputDTO.getLon() != null;
    }

    private Mono<Ubicacion> CrearUbicacionConLocalidad(LocalidadInputDTO localidadInputDTO) {
        return this.georefAdapter.centroideLocalidad(localidadInputDTO.getNombre()).map(
                c -> {
                    Provincia provincia = Provincia.builder()
                            .nombre(DEFAULT)
                            .pais(Pais.builder().nombre(defaultPais).build())
                            .build();
                    Municipio municipio = Municipio.builder()
                            .nombre(DEFAULT)
                            .provincia(provincia)
                            .build();
                    Localidad localidad = Localidad.builder()
                            .nombre(localidadInputDTO.getNombre())
                            .municipio(municipio)
                            .build();
                    return Ubicacion.builder()
                            .latitud(String.valueOf(c.lat()))
                            .longitud(String.valueOf(c.lon()))
                            .localidad(localidad)
                            .build();
                }
        );
    }

    private Mono<Ubicacion> CrearUbicacionConMunicipio(MunicipioInputDTO municipioInputDTO) {
        return this.georefAdapter.centroideMunicipio(municipioInputDTO.getNombre()).map(
                c -> {
                    Provincia provincia = Provincia.builder()
                            .nombre(DEFAULT)
                            .pais(Pais.builder().nombre(defaultPais).build())
                            .build();
                    Municipio municipio = Municipio.builder()
                            .nombre(municipioInputDTO.getNombre())
                            .provincia(provincia)
                            .build();
                    Localidad localidad = Localidad.builder()
                            .nombre(DEFAULT)
                            .municipio(municipio)
                            .build();
                    return Ubicacion.builder()
                            .latitud(String.valueOf(c.lat()))
                            .longitud(String.valueOf(c.lon()))
                            .localidad(localidad)
                            .build();
                }
        );
    }

    private Mono<Ubicacion> CrearUbicacionConProvincia(ProvinciaInputDTO provinciaInputDTO) {
        return this.georefAdapter.centroideProvincia(provinciaInputDTO.getNombre()).map(
                c -> {
                    Provincia provincia = Provincia.builder()
                            .nombre(provinciaInputDTO.getNombre())
                            .pais(Pais.builder().nombre(defaultPais).build())
                            .build();
                    Municipio municipio = Municipio.builder()
                            .nombre(DEFAULT)
                            .provincia(provincia)
                            .build();
                    Localidad localidad = Localidad.builder()
                            .nombre(DEFAULT)
                            .municipio(municipio)
                            .build();
                    return Ubicacion.builder()
                            .latitud(String.valueOf(c.lat()))
                            .longitud(String.valueOf(c.lon()))
                            .localidad(localidad)
                            .build();
                }
        );
    }

    private Mono<Ubicacion> buscarUbicacionPorLocaliadad(UbicacionInputDTO ubiInputDTO) {
        final Pais pais = Pais.builder()
                .nombre(defaultPais)
                .build();

        if (ubiInputDTO.getLocalidad() == null) {
            return Mono.empty();
        }
        final String nombreLocalidad = ubiInputDTO.getLocalidad().getNombre();
        if (ubiInputDTO.getLocalidad().getMunicipio() == null) {
            return Mono.empty();
        }
        final String nombreMunicipio = ubiInputDTO.getLocalidad().getMunicipio().getNombre();
        if (ubiInputDTO.getLocalidad().getMunicipio().getProvincia() == null) {
            return Mono.empty();
        }
        final String nombreProvincia = ubiInputDTO.getLocalidad().getMunicipio().getProvincia().getNombre();

        // Encadenar las búsquedas reactivas usando Mono.zip y flatMap
        // Se usa flatMap para la primera búsqueda y luego Mono.zip para paralelizar
        // o simplemente combinar el resultado de las otras búsquedas.

        return this.localidadRepository.findByNombre(nombreLocalidad)
                .switchIfEmpty(Mono.empty())
                .flatMap(loc -> Mono.zip(
                        Mono.just(loc),
                        this.municipioRepository.findByNombre(nombreMunicipio).switchIfEmpty(Mono.empty()),
                        this.provinciaRepository.findByNombre(nombreProvincia).switchIfEmpty(Mono.empty())
                ))
                .filter(tuple -> tuple.getT1() != null && tuple.getT2() != null && tuple.getT3() != null)
                // Mapear la tupla resultante al objeto Ubicacion
                .map(tuple -> {
                    Localidad loc = tuple.getT1();
                    Municipio mun = tuple.getT2();
                    Provincia prov = tuple.getT3();

                    return this.mergearUbicaciones(loc, mun, prov, pais, ubiInputDTO);
                });
    }

    private Ubicacion mergearUbicaciones(Localidad loc, Municipio mun, Provincia prov, Pais pais, UbicacionInputDTO ubiInputDTO) {
        Provincia provinciaCompleta = Provincia.builder()
                .nombre(prov.getNombre())
                .pais(pais)
                .build();
        Municipio municipioCompleto = Municipio.builder()
                .nombre(mun.getNombre())
                .provincia(provinciaCompleta)
                .build();
        Localidad localidadCompleta = Localidad.builder()
                .nombre(loc.getNombre())
                .municipio(municipioCompleto)
                .build();
        return Ubicacion.builder()
                .calleAltura(ubiInputDTO.getCalleYAltura())
                .localidad(localidadCompleta)
                .latitud(ubiInputDTO.getLat())
                .longitud(ubiInputDTO.getLon())
                .build();
    }

    private Mono<Localidad> handleLocalidad(UbicacionInputDTO ubiInputDTO) {
        if (ubiInputDTO.getLocalidad() == null)
            return Mono.empty();

        String nombreLocalidad = ubiInputDTO.getLocalidad().getNombre();

        return localidadRepository.findByNombre(nombreLocalidad)
                .switchIfEmpty(
                        georefAdapter.searchLocalidad(nombreLocalidad)
                                .flatMap(locGeoref ->
                                        localidadRepository.findByNombre(locGeoref.getNombre())
                                                .switchIfEmpty(Mono.error(new LocalidadNotFound(nombreLocalidad)))
                                )
                )
                .onErrorResume(e -> Mono.error(new LocalidadNotFound(nombreLocalidad)));
    }


    private boolean noTieneMunicipioOrProvincia(UbicacionInputDTO ubiInputDTO) {
        return ubiInputDTO.getLocalidad().getMunicipio() == null ||
                ubiInputDTO.getLocalidad().getMunicipio().getProvincia() == null ||
                ubiInputDTO.getLocalidad().getMunicipio().getNombre() == null ||
                ubiInputDTO.getLocalidad().getMunicipio().getProvincia().getNombre() == null;
    }
}
