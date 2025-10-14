package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EstadisticaHechosCategoriaDTO {
    private Long cantidadHechos;
    private String categoria;
    private LocalDateTime fechaElaboracion;
}
