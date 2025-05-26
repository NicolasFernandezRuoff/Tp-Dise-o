package ar.edu.utn.frba.dds.metaMapa.models.dtos;

import lombok.Data;

@Data
public class ubicacionDTO {
    private String latitud;
    private String longitud;

    public ubicacionDTO(String latitud, String longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }
}
