package ar.edu.utn.frba.dds.metaMapa.models;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import lombok.Getter;

import java.util.List;

@Getter
public class ModelColeccionVO {
    private ColeccionDTO coleccion;
    private List<CategoriaDTO> todasLasCategorias;
    private List<ProvinciaDTO> todasLasProvincias;
    private List<MunicipioDTO> todosLosMunicipios;
    private List<LocalidadDTO> todasLasLocalidades;
    private FiltroColeccionDTO filtrosAplicados; // ToDo
}
