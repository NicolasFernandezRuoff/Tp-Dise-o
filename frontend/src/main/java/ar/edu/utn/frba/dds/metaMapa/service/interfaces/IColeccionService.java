package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;

import java.util.List;

public interface IColeccionService {
    List<ColeccionDTO> buscarTodas(FiltrosAgregadorDTO filtros);
    ColeccionDTO crearColeccion(ColeccionDTO nuevaColeccion);
    List<HechoOutputDTO> obtenerHechosDe(Long idColeccion, ModoNavegacion modo);
    List<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso();
    ColeccionDTO obtenerColeccionPorId(Long id);
    Void eliminarColeccion(Long idColeccion);
    ColeccionDTO modificarColeccion(ColeccionDTO coleccion, ColeccionDTO coleccionBase);
}
