package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;

public interface ICategoriaService {
    CategoriaOutputDTO create(CategoriaInputDTO categoria);
    Void delete(Long id);
}
