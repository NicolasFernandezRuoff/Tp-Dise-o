package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import reactor.core.publisher.Flux;

public interface IMunicipioService {
    Flux<MunicipioDTO> getMunicipios(String agregacionUrl);
}
