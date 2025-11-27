package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EstadisticaHechosHoraCategoriaDTO implements IEstadisticaDTO{
    private int hora;
    private String categoria;
    private long cantidadHechos;
    private LocalDateTime fechaElaboracion;
}
