package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.normalizadoresUbicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.LocalidadAdapterGeoref;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class LocalidadNormalizer {
    private final ILocalidadRepository localidadRepository;
    private final LocalidadAdapterGeoref localidadAdapter;
    private final String DEFAULT = "DESCONOCIDO";

    public LocalidadNormalizer(ILocalidadRepository localidadRepository,
                               LocalidadAdapterGeoref localidadAdapter) {
        this.localidadRepository = localidadRepository;
        this.localidadAdapter = localidadAdapter;
    }

    public Mono<Localidad> obtenerLocalidad(String nombreLocalidad, Municipio municipio) {
        // Si el nombre es null o vacío, usar DEFAULT directamente
        if (nombreLocalidad == null || nombreLocalidad.trim().isEmpty() || nombreLocalidad.equals("-")) {
            return localidadRepository.findByNombreAndMunicipio(DEFAULT, municipio)
                    .switchIfEmpty(localidadRepository.save(
                            Localidad.builder().nombre(DEFAULT).municipio(municipio).build()
                    ));
        }
        
        return localidadRepository.findByNombreAndMunicipio(nombreLocalidad, municipio)
                .switchIfEmpty(
                        localidadAdapter.searchLocalidad(nombreLocalidad)
                                .flatMap(l -> localidadRepository.findByNombreAndMunicipio(l.getNombre(), municipio)
                                .switchIfEmpty(localidadRepository.save(
                                        Localidad.builder().nombre(DEFAULT).municipio(municipio).build()
                                ))
                )
                .onErrorResume(e -> localidadRepository.findByNombreAndMunicipio(DEFAULT, municipio)
                        .switchIfEmpty(localidadRepository.save(
                                Localidad.builder().nombre(DEFAULT).municipio(municipio).build()
                        ))));
    }
}
