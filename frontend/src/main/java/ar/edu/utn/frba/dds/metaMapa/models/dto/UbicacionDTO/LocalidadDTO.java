package ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO;

import lombok.*;


@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LocalidadDTO {
    private String nombre;
    private MunicipioDTO municipio = new MunicipioDTO();
}
