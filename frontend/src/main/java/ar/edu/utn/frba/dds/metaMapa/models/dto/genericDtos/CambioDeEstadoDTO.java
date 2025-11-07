package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioDeEstadoDTO {
    private Long id;
    private String estado; // o usar EstadoSolicitud directamente
    private LocalDateTime tiempoDeEstado;
    private Long idAdmin;
}
