package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;


import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;

public interface ICategoriaController {
    /**
     *
     */
    CategoriaOutputDTO create(CategoriaInputDTO categoria);
    Void delete(Long id);
}
