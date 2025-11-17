package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.normalizadoresUbicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.MunicipiosAdapterGeoref;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class MunicipioNormalizer {
    private final IMunicipioRepository municipioRepository;
    private final MunicipiosAdapterGeoref municipiosAdapter;
    private final String DEFAULT = "DESCONOCIDO";

    public MunicipioNormalizer(IMunicipioRepository municipioRepository,
                               MunicipiosAdapterGeoref municipiosAdapter) {
        this.municipioRepository = municipioRepository;
        this.municipiosAdapter = municipiosAdapter;
    }

    public Mono<Municipio> obtenerMunicipio(String nombreMunicipio, Provincia provincia) {
        // Si el nombre es null o vacío, usar DEFAULT directamente
        if (nombreMunicipio == null || nombreMunicipio.trim().isEmpty() || nombreMunicipio.equals("-")) {
            return municipioRepository.findByNombreAndProvincia(DEFAULT, provincia)
                    .switchIfEmpty(municipioRepository.save(
                            Municipio.builder().nombre(DEFAULT).provincia(provincia).build()
                    ));
        }
        
        return municipioRepository.findByNombreAndProvincia(nombreMunicipio, provincia)
                .switchIfEmpty(
                        municipiosAdapter.searchMunicipio(nombreMunicipio)
                                .flatMap(m -> municipioRepository.findByNombreAndProvincia(m.getNombre(), provincia)
                                .switchIfEmpty(municipioRepository.save(
                                        Municipio.builder().nombre(DEFAULT).provincia(provincia).build()
                                ))
                )
                .onErrorResume(e -> municipioRepository.findByNombreAndProvincia(DEFAULT, provincia)
                        .switchIfEmpty(municipioRepository.save(
                                Municipio.builder().nombre(DEFAULT).provincia(provincia).build()
                        ))));
    }
}
