package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionRepository {
    Mono<List<Fuente>> getFuentesById(Long id);
    Mono<Coleccion> save(Coleccion coleccion);
    Mono<Coleccion> findById(Long id);
}
