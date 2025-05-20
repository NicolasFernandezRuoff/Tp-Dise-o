package main.java.models.dtos;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HechoOutputDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;

    //Esto sirve para que se recastee de una como localDateTime para respetar el tipo del JSON
    @JsonProperty("fecha_hecho")
    private LocalDateTime fechaHecho;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

}

// Ejemplo de objeto traido por la API de la catedra
//"id": 99,
//"titulo": "Impacto de Derrumbe de cerro en comunidad de Cosquín, Córdoba",
//"descripcion": "Severa derrumbe de cerro impactó en la localidad de Cosquín, Córdoba. El incidente bloqueando las principales vías de acceso. Se han habilitado refugios temporales para las familias afectadas.",
//"categoria": "Derrumbe de cerro",
//"latitud": -31.255167,
//"longitud": -64.418648,
//"fecha_hecho": "2015-03-04T00:00:00.000000Z",
//"created_at": "2025-05-06T22:14:15.000000Z",
//"updated_at": "2025-05-06T22:14:15.000000Z"
