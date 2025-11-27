package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EstadisticaHechosProvinciaCategoriaDTO implements IEstadisticaDTO {
    private String nombreProvincia;
    private String categoria;
    private long cantidadHechos;
    private LocalDateTime fechaElaboracion;
}
