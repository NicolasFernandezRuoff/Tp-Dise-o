package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ProvinciaInputDTO {
    private String nombre;
    private PaisInputDTO pais;
    private Long id;
}
