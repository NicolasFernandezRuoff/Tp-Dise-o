package ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionSOLOPARAVIEWDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

public interface IUbicacionService {
    List<LocalidadDTO> getLocalidades(String mu);
    List<ProvinciaDTO> getProvincias();
    List<MunicipioDTO> getMunicipios(String prov);
    List<Map<String, Object>> mapearUbicaciones(List<ColeccionSOLOPARAVIEWDTO> colecciones, FiltrosAgregadorDTO filtros);
    String mapearUbicacionesAJson(List<ColeccionSOLOPARAVIEWDTO> colecciones, FiltrosAgregadorDTO filtros);
    String mapearUbicacionesDeHechosAJson(List<HechoOutputDTO> hechos);
    List<Map<String, Object>> mapearUbicacionesdeHecho(List<HechoOutputDTO> hechos);
}
