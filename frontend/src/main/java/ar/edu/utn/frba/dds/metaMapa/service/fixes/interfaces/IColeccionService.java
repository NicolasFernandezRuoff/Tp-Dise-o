package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.ModelColeccionVO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Optional;

public interface  IColeccionService {
    Flux<ColeccionDTO> buscarTodas(FiltroColeccionDTO filtros);
    Mono<ColeccionAgregacion> crearColeccion(ColeccionDTO nuevaColeccion);
    Flux<HechoInputDTO> obtenerHechosDe(Long idColeccion);
    Flux<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso();
}
