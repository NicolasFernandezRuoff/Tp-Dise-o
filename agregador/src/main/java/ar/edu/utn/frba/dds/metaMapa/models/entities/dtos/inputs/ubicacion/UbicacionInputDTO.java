package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

@Builder
@Data
@Getter
public class UbicacionInputDTO {
    private String calle;
    private String altura;
    @JsonProperty("latitud")
    private String lat;
    @JsonProperty("longitud")
    private String lon;
    private Long id;
    private LocalidadInputDTO localidad;

}