package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionService {
    List<ColeccionDTO> buscarTodas(FiltrosAgregadorDTO filtros);
    ColeccionDTO crearColeccion(ColeccionDTO nuevaColeccion);
    List<HechoOutputDTO> obtenerHechosDe(Long idColeccion, ModoNavegacion modo, FiltroColeccionDTO filtros);
    List<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso();
    ColeccionDTO obtenerColeccionPorId(Long id);
    List<HechoOutputDTO> buscarTodasFiltrado(FiltrosAgregadorDTO filtros);
}
