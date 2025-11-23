package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

public interface IUbicacionService {
    List<LocalidadDTO> getLocalidades(String mu);
    List<ProvinciaDTO> getProvincias();
    List<MunicipioDTO> getMunicipios(String prov);
    String mapearUbicacionesAJson(List<ColeccionDTO> colecciones);
    List<Map<String, Object>> mapearUbicaciones(List<ColeccionDTO> colecciones);
}
