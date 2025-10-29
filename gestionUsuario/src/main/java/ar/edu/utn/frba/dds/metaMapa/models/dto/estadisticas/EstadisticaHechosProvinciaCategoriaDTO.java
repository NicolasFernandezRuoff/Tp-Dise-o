package ar.edu.utn.frba.dds.metaMapa.models.dto.estadisticas;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaHechosProvinciaCategoriaDTO {
    private Long cantidadHechos;
    private String categoria;
    private String nombreProvincia;
}

