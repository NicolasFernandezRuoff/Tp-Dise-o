package ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO;


import lombok.*;

@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MunicipioDTO {
    private String nombre;
    private ProvinciaDTO provincia = new ProvinciaDTO();
}
