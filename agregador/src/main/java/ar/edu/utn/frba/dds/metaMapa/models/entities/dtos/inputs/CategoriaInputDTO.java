package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Builder
public class CategoriaInputDTO {
    @NotNull
    private String categoria;

    private Long id;
}
