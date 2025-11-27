package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaHechosProvinciaColeccionDTO implements IEstadisticaDTO {
    private long coleccion;
    private String nombreColeccion;
    private String nombreProvincia;
    private long cantidadHechos;
    private LocalDateTime fechaElaboracion;
}
