package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class MunicipioInputDTO {
    private String nombre;
    private Long id;
    private ProvinciaInputDTO provincia;

}
