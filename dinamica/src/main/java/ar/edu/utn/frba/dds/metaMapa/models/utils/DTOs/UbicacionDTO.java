package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UbicacionDTO {
    private String latitud;
    private String longitud;
}