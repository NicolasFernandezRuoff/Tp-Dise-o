package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Data;

@Data
public class UbicacionOutputDTO {
    private Long id;
    private String calleAltura;
    private String latitud;
    private String longitud;
    private LocalidadOutputDTO localidad;


}
