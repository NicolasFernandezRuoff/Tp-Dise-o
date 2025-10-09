package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ProvinciaOutputDTO {
    private String nombre;
    private Long id;
}
