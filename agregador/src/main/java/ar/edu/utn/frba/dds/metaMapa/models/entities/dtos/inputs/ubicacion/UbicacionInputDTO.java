package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UbicacionInputDTO {
    private String calleYAltura;
    private String lat;
    private String lon;
    private Long id;
    private LocalidadInputDTO localidad;

}
