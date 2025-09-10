package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class CategoriaOutputDTO {
    @NotNull
    private String categoria;

    @NotNull
    private Long id;
}
