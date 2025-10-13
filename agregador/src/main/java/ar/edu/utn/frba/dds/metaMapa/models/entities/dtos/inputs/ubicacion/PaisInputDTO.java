package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PaisInputDTO {
    private String nombre;
    private Long id;

    public PaisInputDTO(String nombre, Long id) {
        this.nombre = nombre;
        this.id = id;
    }
}
