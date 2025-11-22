package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;

import java.time.LocalDateTime;

public class CategoriaMapper {
    public static Categoria toDomain(CategoriaInputDTO categoriaDTO) {
        Categoria categoria = new Categoria();
        categoria.setDescripcion(categoriaDTO.getCategoria());
        categoria.setCreated_at(LocalDateTime.now());
        return categoria;
    }

    public static CategoriaOutputDTO toDTO(Categoria categoria) {
        CategoriaOutputDTO categoriaOutputDTO = CategoriaOutputDTO.builder().build();
        categoriaOutputDTO.setId(categoria.getId());
        categoriaOutputDTO.setCategoria(categoria.getDescripcion());
        return categoriaOutputDTO;
    }

    public static Categoria outputToDomain(CategoriaOutputDTO categoriaOutputDTO) {
        Categoria categoria = new Categoria();
        categoria.setDescripcion(categoriaOutputDTO.getCategoria());
        categoria.setId(categoriaOutputDTO.getId());
        return categoria;
    }
}
