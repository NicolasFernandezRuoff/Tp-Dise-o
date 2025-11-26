package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class FiltrosDTO {
    private String categoria;
    private String titulo;
    private String fechaInicio;
    private String fechaFin;
    private String latitud;
    private String longitud;

    private Boolean eliminado = false;
}
