package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaHechosCategoriaDTO {
    private Long cantidadHechos;
    private String categoria;
    private LocalDateTime fechaElaboracion;
}

