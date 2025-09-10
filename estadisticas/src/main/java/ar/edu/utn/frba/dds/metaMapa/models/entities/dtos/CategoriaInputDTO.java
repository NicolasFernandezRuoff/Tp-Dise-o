package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoriaInputDTO {
    @JsonProperty("categoria")
    private String nombre;
    private Long id;

    public Categoria fromEntity() {
        return new Categoria(id, nombre);
    }
}
