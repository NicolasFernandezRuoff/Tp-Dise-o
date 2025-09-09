package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones.Municipio;
import lombok.Builder;
import lombok.Data;


@Builder
@Data
public class LocalidadDTO {
    private String nombre;
    private MunicipioDTO municipio;
}
