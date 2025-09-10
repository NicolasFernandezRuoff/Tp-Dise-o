package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoriaInputDTO {
    private String nombre;
    private Long id;

    public Categoria fromEntity() {
        return new Categoria(id, nombre);
    }
}
