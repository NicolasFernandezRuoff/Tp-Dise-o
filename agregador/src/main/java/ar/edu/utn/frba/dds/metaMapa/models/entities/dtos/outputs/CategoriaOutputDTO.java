package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CategoriaOutputDTO {
    @NotNull
    private String categoria;

    @NotNull
    private Long id;
}
