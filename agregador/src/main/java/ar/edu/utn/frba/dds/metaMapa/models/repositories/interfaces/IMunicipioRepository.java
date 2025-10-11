package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IMunicipioRepository {
    Flux<Municipio> saveAll(List<Municipio> municipios);

    Mono<Municipio> findByNombre(String nombre);
}
