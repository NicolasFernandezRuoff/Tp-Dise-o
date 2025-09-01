package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoProvider {

    Mono<List<HechoDTO>> findAllHechos(Coleccion c);

    Mono<List<HechoDTO>> findHechosPerFuente(List<Fuente> fuentes);

    // ToDo: chequear la union de hechos
    Flux<Hecho> findHechosConsensuados(String idColeccion);
}
