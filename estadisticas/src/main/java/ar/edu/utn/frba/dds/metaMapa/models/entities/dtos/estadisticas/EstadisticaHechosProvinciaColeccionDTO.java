package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EstadisticaHechosProvinciaColeccionDTO implements IEstadisticaDTO {
    private long coleccion;
    private String nombreProvincia;
    private long cantidadHechos;
    private LocalDateTime fechaElaboracion;
}
