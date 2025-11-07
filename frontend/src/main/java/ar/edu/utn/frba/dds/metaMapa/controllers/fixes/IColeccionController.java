package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import reactor.core.publisher.Mono;

public interface IColeccionController {
    Mono<ColeccionDTO> findById(Long idColeccion, FiltroColeccionDTO filtros);
    Mono<ColeccionAgregacion> create(ColeccionDTO nuevaColeccion);
}
