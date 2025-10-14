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
    private String calleYAltura;
    @JsonProperty("latitud")
    private String lat;
    @JsonProperty("longitud")
    private String lon;
    private Long id;
    private LocalidadInputDTO localidad;

    private String calle;
    private Long altura;

    @JsonProperty("calle")
    public void setCalle(String calle) {
        this.calle = calle;
        actualizarCalleYAltura();
    }

    @JsonProperty("altura")
    public void setAltura(Long altura) {
        this.altura = altura;
        actualizarCalleYAltura();
    }

    private void actualizarCalleYAltura() {
        if (this.calle != null && this.altura != null) {
            this.calleYAltura = this.calle + " " + this.altura;
        }
    }
}