package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EstadisticaHechosCategoriaDTO implements IEstadisticaDTO {
    private Long cantidadHechos;
    private String categoria;
    private LocalDateTime fechaElaboracion;
}
