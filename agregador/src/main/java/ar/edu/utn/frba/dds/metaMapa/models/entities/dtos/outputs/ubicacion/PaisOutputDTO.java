package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PaisOutputDTO {
    private String nombre;
    private Long id;
}
