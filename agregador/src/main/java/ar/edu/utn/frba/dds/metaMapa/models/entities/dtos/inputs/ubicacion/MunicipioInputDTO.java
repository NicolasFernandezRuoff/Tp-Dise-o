package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MunicipioInputDTO {
    private String nombre;
    private Long id;
    public ProvinciaInputDTO provincia;
}
