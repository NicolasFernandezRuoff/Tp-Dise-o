package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IColeccionService {
    Flux<ColeccionDTO> buscarTodas(FiltroColeccionDTO filtros);
    Mono<ColeccionDTO> crearColeccion(ColeccionDTO nuevaColeccion);
    Flux<HechoInputDTO> obtenerHechosDe(Long idColeccion, ModoNavegacion modo);
    Flux<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso();
}
