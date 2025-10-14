package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MunicipioDTO {
    private String nombre;
    private ProvinciaDTO provincia;
}
