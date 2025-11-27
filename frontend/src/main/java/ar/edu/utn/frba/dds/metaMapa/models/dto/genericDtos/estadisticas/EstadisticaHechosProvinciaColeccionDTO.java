package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaHechosProvinciaColeccionDTO {
    private Long cantidadHechos;
    private Long coleccion;
    private String nombreColeccion;
    private String nombreProvincia;
}

