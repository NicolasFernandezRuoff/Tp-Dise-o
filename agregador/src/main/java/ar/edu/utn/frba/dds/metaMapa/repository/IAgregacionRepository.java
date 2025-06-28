package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Coleccion;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAgregacionRepository {
    Mono<List<Fuente>> findAllFuentes();
    Mono<Hecho> saveHecho(Hecho hecho);
    Mono<List<Hecho>> findHechosPerCollection(Long idColeccion);
    Mono<Coleccion> findColeccionById(Long id);
    Mono<List<Hecho>> findAllHechos();
    Mono<Fuente> saveFuente(Fuente fuente);
}
