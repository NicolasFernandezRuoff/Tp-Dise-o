package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechosConsensuadosService {
    Mono<List<HechoDTO>> findHechosConsensuados(String idColeccion,
                                                ModoNavegacion modo,
                                                List<String> criteriosString);
}
