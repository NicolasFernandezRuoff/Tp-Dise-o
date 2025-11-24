package ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;

import java.util.List;

public interface IMunicipioService {
    List<MunicipioDTO> getMunicipios(String agregacionUrl, String prov);
}
