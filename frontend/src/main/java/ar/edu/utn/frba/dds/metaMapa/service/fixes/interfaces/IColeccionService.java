package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.ModelColeccionVO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import reactor.core.publisher.Mono;

public interface IColeccionService {
    Mono<ModelColeccionVO> findById(Long idColeccion, FiltroColeccionDTO filtros);
    Mono<ColeccionAgregacion> crearColeccion(ColeccionDTO nuevaColeccion);
}
