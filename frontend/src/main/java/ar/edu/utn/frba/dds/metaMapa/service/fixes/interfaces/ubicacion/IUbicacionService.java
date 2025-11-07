package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import reactor.core.publisher.Flux;

public interface IUbicacionService {
    Flux<LocalidadDTO> getLocalidades();
    Flux<ProvinciaDTO> getProvincias();
    Flux<MunicipioDTO> getMunicipios();
}
