package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MunicipioOutputDTO {
    public String nombre;
    public Long id;
}
