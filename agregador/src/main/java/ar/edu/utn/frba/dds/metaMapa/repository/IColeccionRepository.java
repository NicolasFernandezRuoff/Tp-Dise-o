package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionRepository {
    Mono<List<Hecho>> findHechosByFuenteKeys(List<FuenteKey> fuenteKeys);
    Mono<Hecho> save(Hecho hecho);
    Mono<Coleccion> findById(Long id);
}
