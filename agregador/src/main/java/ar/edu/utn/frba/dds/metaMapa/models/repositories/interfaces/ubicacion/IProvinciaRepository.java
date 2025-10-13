package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IProvinciaRepository {
    Flux<Provincia> saveAll(List<Provincia> provincias);
    Flux<Provincia> findAll();
    Mono<Provincia> findByNombre(String nombre);
    Mono<Provincia> save(Provincia provincia);
}