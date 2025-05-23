package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionesRespository {
    Mono<Void> guardarColecciones(Integer idFuente, List<ColeccionesOutputDTO> colecciones);
    Mono<Void> guardarHechosPorColeccion(Integer idColeccion, List<HechoOutputDTO> hechos);
}
