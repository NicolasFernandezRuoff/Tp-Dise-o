package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.LocalidadNotFound;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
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

    public Mono<Ubicacion> normalizarUbicacion(HechoInputDTO hechoInputDTO) {
        UbicacionInputDTO ubiInputDTO = hechoInputDTO.getUbicacion();

        // Solo tiene lat y long --> caso de csv o proxy catedra
        if (this.tieneLatLon(ubiInputDTO)) {
            if (tieneLocalidad(ubiInputDTO))
                return this.armarUbicacionPorLocalidad(ubiInputDTO);
            System.out.println("Llegué");
            return georefAdapter.locationNormalizer(ubiInputDTO)
                    .map(u -> {
                        u.setCalleAltura(ubiInputDTO.getCalleYAltura() != null ? ubiInputDTO.getCalleYAltura() : "DESCONOCIDO");
                        return u;
                    }
            );
        }
        System.out.println("La cagué?");
        if (this.tieneLocalidad(ubiInputDTO))
            return this.crearUbicacionConLocalidad(ubiInputDTO.getLocalidad());
        else if (this.tieneMunicipio(ubiInputDTO))
            return this.crearUbicacionConMunicipio(ubiInputDTO.getLocalidad().getMunicipio());
        else if (this.tieneProvincia(ubiInputDTO))
            return this.crearUbicacionConProvincia(ubiInputDTO.getLocalidad().getMunicipio().getProvincia());
        else
            return Mono.error(new CampoObligatorioException(
                    "La ubicación para el Hecho: " + hechoInputDTO.getIdHechoExterno() +
                            " de origen: " + hechoInputDTO.getOrigen() + "no existe. Se descarta"));

    }

    private Mono<Ubicacion> armarUbicacionPorLocalidad(UbicacionInputDTO ubiInputDTO) {
        Pais pais = Pais.builder().nombre(defaultPais).build();
        // Sabemos de por sí que localidad existe si entra acá
        String nombreLocalidad = ubiInputDTO.getLocalidad().getNombre();
        String nombreMunicipio = tieneMunicipio(ubiInputDTO) ? ubiInputDTO.getLocalidad().getMunicipio().getNombre() : null;
        String nombreProvincia = tieneProvincia(ubiInputDTO) ? ubiInputDTO.getLocalidad().getMunicipio().getProvincia().getNombre() : null;

        Mono<Localidad> localidadMono =
                this.localidadRepository.findByNombre(nombreLocalidad)
                        .switchIfEmpty(
                                this.georefAdapter.searchLocalidad(nombreLocalidad)
                                        .flatMap(l -> this.localidadRepository.findByNombre(l.getNombre()))
                                        .switchIfEmpty(Mono.just(Localidad.builder()
                                                .nombre(DEFAULT)
                                                .build()))
                        )
                        // Por si tira error Georef
                        .onErrorResume(e -> Mono.just(Localidad.builder()
                                .nombre(DEFAULT)
                                .build()));;

        Mono<Municipio> municipioMono = (nombreMunicipio != null) ?
                municipioRepository.findByNombre(nombreMunicipio)
                        .switchIfEmpty(
                                georefAdapter.locationNormalizer(ubiInputDTO)
                                        .map(Ubicacion::getLocalidad)
                                        .map(Localidad::getMunicipio)
                        )
                        .defaultIfEmpty(Municipio.builder()
                                .nombre(DEFAULT)
                                .build())
                : Mono.just(Municipio.builder()
                        .nombre(DEFAULT)
                        .build());

        // Provincia: BD → Georef → BD
        Mono<Provincia> provinciaMono = (nombreProvincia != null) ?
                provinciaRepository.findByNombre(nombreProvincia)
                        .switchIfEmpty(
                                georefAdapter.locationNormalizer(ubiInputDTO)
                                        .map(Ubicacion::getLocalidad)
                                        .map(l -> l.getMunicipio().getProvincia())
                        )
                        .defaultIfEmpty(Provincia.builder()
                                .nombre(DEFAULT)
                                .pais(pais)
                                .build())
                : Mono.just(Provincia.builder()
                        .nombre(DEFAULT)
                        .pais(pais)
                        .build());

        return Mono.zip(localidadMono, municipioMono, provinciaMono)
                .map(tuple -> {
                    Localidad loc = tuple.getT1();
                    Municipio mun = tuple.getT2();
                    Provincia prov = tuple.getT3();

                    return Ubicacion.builder()
                            .calleAltura(ubiInputDTO.getCalleYAltura() != null ? ubiInputDTO.getCalleYAltura() : DEFAULT)
                            .latitud(ubiInputDTO.getLat())
                            .longitud(ubiInputDTO.getLon())
                            .localidad(
                                    Localidad.builder()
                                            .nombre(loc.getNombre())
                                            .municipio(
                                                    Municipio.builder()
                                                            .nombre(mun.getNombre())
                                                            .provincia(
                                                                    Provincia.builder()
                                                                            .nombre(prov.getNombre())
                                                                            .pais(pais)
                                                                            .build())
                                                            .build())
                                            .build())
                            .build();
                });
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

    private Ubicacion crearUbicacionSegun(String nombreLocalidad,
                                            String nombreMunicipio,
                                            String nombreProvincia,
                                            Centroide centroide) {
        Provincia provincia = Provincia.builder()
                .nombre(nombreProvincia)
                .pais(Pais.builder().nombre(defaultPais).build())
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


}
