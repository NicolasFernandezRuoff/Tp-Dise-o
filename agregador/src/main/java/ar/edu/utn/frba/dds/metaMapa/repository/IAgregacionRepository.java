package ar.edu.utn.frba.dds.metaMapa.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAgregacionRepository {
    Mono<List<Fuente>> findAllFuentes();
    Mono<Hecho> saveHecho(Hecho hecho);
    Mono<List<Hecho>> findHechosPerCollection(String idColeccion);
    Mono<Coleccion> findColeccionById(String id);
    Mono<List<Hecho>> findAllHechos();
    Mono<Fuente> saveFuente(Fuente fuente);
    Mono<Hecho> findHechoByID(HechoKey claveHecho);
}
