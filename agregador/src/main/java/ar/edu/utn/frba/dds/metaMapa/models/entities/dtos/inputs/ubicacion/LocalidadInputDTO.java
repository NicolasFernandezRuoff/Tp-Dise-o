package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class LocalidadInputDTO {
    private String nombre;
    private Long id;
    private MunicipioInputDTO municipio;
}
