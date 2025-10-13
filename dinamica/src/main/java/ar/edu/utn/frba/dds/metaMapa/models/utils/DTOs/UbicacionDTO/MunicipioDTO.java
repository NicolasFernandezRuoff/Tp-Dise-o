package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class MunicipioDTO {
    private String nombre;
    private ProvinciaDTO Provincia;
}
