package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones.Municipio;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocalidadDTO {
    private String nombre;
    private MunicipioDTO municipio;
}
