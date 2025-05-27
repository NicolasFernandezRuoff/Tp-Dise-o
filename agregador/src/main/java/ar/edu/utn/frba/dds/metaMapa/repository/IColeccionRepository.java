package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.hechos.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionRepository {
    Mono<List<Hecho>> obtenerHechosPorColeccion(Long coleccionId);
    Mono<Hecho> save(Hecho hecho);

}
