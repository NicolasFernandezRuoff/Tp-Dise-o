package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechosProvider {
    Mono<List<HechoDTO>> findHechosFrom(String idColeccion,
                                                 ModoNavegacion modo,
                                                 List<String> criterios);
    Mono<List<HechoDTO>> findAllHechos(String idColeccion);
}
