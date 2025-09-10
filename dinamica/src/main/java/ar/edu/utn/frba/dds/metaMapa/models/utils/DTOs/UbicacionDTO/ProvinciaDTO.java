package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ProvinciaDTO {
    private String nombre;
    private PaisDTO pais;
}
