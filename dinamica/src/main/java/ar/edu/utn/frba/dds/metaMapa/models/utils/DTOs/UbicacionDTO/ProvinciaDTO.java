package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO;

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
public class ProvinciaDTO {
    private String nombre;
    private PaisDTO pais;
}
