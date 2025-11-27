package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import ar.edu.utn.frba.dds.metaMapa.models.enums.EstadoModificacion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CambioEstadoDinamica {
    private EstadoModificacion estado;
    private LocalDateTime fechaCambio;
}
