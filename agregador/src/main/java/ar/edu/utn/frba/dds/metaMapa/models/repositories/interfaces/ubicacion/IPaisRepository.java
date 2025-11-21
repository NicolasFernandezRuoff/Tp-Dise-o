package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import reactor.core.publisher.Mono;

public interface IPaisRepository {
    Mono<Pais> save(Pais pais);
    Mono<Pais> findById(Long id);
    Mono<Pais> findByNombre(String nombre);
}
