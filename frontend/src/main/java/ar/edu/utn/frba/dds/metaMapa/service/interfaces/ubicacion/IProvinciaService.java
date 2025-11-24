package ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;

import java.util.List;

public interface IProvinciaService {
    List<ProvinciaDTO> getProvincias(String agregacionUrl);
}
