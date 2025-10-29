package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoriaInputDTO {
    @JsonProperty("categoria")
    private String nombre;
    private Long id;

    public Categoria fromEntity() {
        Categoria categoria = new Categoria(nombre);
        categoria.setId(id);
        return categoria;
    }
}
