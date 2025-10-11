package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UbicacionInputDTO {
    private String calleYAltura;
    @JsonProperty("latitud")
    private String lat;
    @JsonProperty("longitud")
    private String lon;
    private Long id;
    private LocalidadInputDTO localidad;

    public String getCalleYAltura() {
        return calleYAltura;
    }

    public String getLat() {
        return lat;
    }

    public String getLon() {
        return lon;
    }

    public Long getId() {
        return id;
    }

    public LocalidadInputDTO getLocalidad() {
        return localidad;
    }
}
