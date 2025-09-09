package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoriaInputDTO {
    private String nombre;
    private Long id;
}
