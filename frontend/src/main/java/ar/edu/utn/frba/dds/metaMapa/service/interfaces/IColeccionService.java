package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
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
    ColeccionSOLOPARAVIEWDTO obtenerColeccionSOLOPARAVIEWPorId(Long id);
    List<HechoOutputDTO> buscarTodasFiltrado(FiltrosAgregadorDTO filtros);
    Void eliminarColeccion(Long idColeccion);
    ColeccionSOLOPARAVIEWDTO modificarColeccion(ColeccionDTO coleccion, ColeccionSOLOPARAVIEWDTO coleccionBase);
    List<ColeccionDTO> buscarTodasSoloColecciones();
}
