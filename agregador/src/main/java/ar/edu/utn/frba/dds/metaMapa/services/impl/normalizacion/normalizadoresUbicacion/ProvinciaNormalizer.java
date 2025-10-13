package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.normalizadoresUbicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.ProvinciasAdapterGeoref;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ProvinciaNormalizer {
    private final IProvinciaRepository provinciaRepository;
    private final ProvinciasAdapterGeoref provinciasAdapterGeoref;
    private final String DEFAULT = "DESCONOCIDO";

    public ProvinciaNormalizer(IProvinciaRepository provinciaRepository,
                               ProvinciasAdapterGeoref provinciasAdapterGeoref) {
        this.provinciaRepository = provinciaRepository;
        this.provinciasAdapterGeoref = provinciasAdapterGeoref;
    }

    public Mono<Provincia> obtenerProvincia(String nombreProvincia, Pais pais) {
        if (nombreProvincia == null) {
            return provinciaRepository.findByNombre(DEFAULT)
                    .switchIfEmpty(Mono.defer(() -> provinciaRepository.save(
                            Provincia.builder().nombre(DEFAULT).pais(pais).build()
                    )));
        }

        return provinciaRepository.findByNombre(nombreProvincia)
                .switchIfEmpty(
                        provinciasAdapterGeoref.searchProvincia(nombreProvincia)
                                .flatMap(p -> provinciaRepository.findByNombre(p.getNombre()))
                                .switchIfEmpty(provinciaRepository.save(
                                        Provincia.builder().nombre(DEFAULT).pais(pais).build()
                                ))
                )
                .onErrorResume(e -> provinciaRepository.findByNombre(DEFAULT)
                        .switchIfEmpty(provinciaRepository.save(
                                Provincia.builder().nombre(DEFAULT).pais(pais).build()
                        )));
    }

}
