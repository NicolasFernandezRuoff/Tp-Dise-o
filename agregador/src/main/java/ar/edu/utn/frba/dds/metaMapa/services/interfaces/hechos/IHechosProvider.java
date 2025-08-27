package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechosProvider {
    Mono<List<HechoDTO>> findAllHechos(String idColeccion);
}
