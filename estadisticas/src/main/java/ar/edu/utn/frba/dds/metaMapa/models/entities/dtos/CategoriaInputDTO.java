package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import com.fasterxml.jackson.annotation.JsonCreator;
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

    @JsonCreator
    public static CategoriaInputDTO fromString(String nombre) {
        return CategoriaInputDTO.builder()
                .nombre(nombre)
                .build();
    }

    public Categoria fromEntity() {
        Categoria categoria = new Categoria(nombre);
        if (id != null) {
            categoria.setId(id);
        }
        return categoria;
    }
}
