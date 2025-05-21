package ar.edu.utn.frba.dds.MetaMapa.fuentes.dtos;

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