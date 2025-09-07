package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class CategoriaInputDTO {
    @NotNull
    private String nombre;
}
