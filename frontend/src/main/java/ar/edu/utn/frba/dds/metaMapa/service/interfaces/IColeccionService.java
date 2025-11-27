package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.service.impl.ColeccionService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionService {
    List<ColeccionSOLOPARAVIEWDTO> buscarTodas(FiltrosAgregadorDTO filtros);
    ColeccionDTO crearColeccion(ColeccionDTO nuevaColeccion);
    List<HechoOutputDTO> obtenerHechosDe(Long idColeccion, Boolean modoCurado, FiltroColeccionDTO filtros, int page, int size);
    List<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso();
    ColeccionDTO obtenerColeccionPorId(Long id);
    ColeccionSOLOPARAVIEWDTO obtenerColeccionSOLOPARAVIEWPorId(Long id);
    List<HechoOutputDTO> buscarTodasFiltrado(FiltrosAgregadorDTO filtros);
    Void eliminarColeccion(Long idColeccion);
    ColeccionSOLOPARAVIEWDTO modificarColeccion(ColeccionDTO coleccion, ColeccionSOLOPARAVIEWDTO coleccionBase);
    List<ColeccionDTO> buscarTodasSoloColecciones();
    Long cantidadDeHechosPorColeccion(Long idCOleccion, FiltroColeccionDTO filtros);
    List<ColeccionDTO>  buscarColeccionConHechoyCantidaFuentes();
    ColeccionSOLOPARAVIEWDTO obtenerColeccionBuenaFuente(Long id);
    List<ColeccionSOLOPARAVIEWDTO> buscarTodosLosIdsTitulosColecciones();
}
