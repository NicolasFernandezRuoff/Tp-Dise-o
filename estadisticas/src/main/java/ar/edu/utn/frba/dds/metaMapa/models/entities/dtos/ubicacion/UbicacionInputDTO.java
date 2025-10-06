package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UbicacionInputDTO {
    private Long id;
    private LocalidadInputDTO localidad;
}
