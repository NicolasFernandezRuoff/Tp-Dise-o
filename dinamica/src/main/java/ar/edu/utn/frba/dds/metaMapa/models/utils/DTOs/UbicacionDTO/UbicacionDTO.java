package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UbicacionDTO {
    private String calle;
    private Long altura;
    private String latitud;
    private String longitud;
    private LocalidadDTO localidad;

}