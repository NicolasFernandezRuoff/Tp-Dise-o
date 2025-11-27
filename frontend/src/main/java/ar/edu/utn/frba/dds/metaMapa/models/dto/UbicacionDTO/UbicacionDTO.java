package ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class UbicacionDTO {
    private String calle;
    private String altura;
    private String latitud;
    private String longitud;
    private LocalidadDTO localidad = new LocalidadDTO();
}