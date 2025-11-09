package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import reactor.core.publisher.Flux;

import java.util.List;

public interface IUbicacionService {
    List<LocalidadDTO> getLocalidades();
    List<ProvinciaDTO> getProvincias();
    List<MunicipioDTO> getMunicipios();
}
