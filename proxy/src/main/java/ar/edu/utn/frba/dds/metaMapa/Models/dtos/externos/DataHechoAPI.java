package ar.edu.utn.frba.dds.metaMapa.models.dtos.externos;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DataHechoAPI {
    @JsonProperty("id")
    private Long id; //": 1,
    @JsonProperty("titulo")
    private String titulo; //: "Situación crítica por Precipitación de granizo",
    @JsonProperty("descripcion")
    private String descripcion; //: "Descripción del desastre",
    @JsonProperty("categoria")
    private String categoria; //: "Precipitación de granizo",
    @JsonProperty("latitud")
    private String latitud; //: -29.19831,
    @JsonProperty("longitud")
    private String longitud; //: -67.533537,
    @JsonProperty("fecha_hecho")
    private LocalDateTime fecha_hecho; //: "2020-10-10T00:00:00.000000Z",
    @JsonProperty("created_at")
    private LocalDateTime created_at; //: "2025-05-06T19:14:14.000000Z",
    @JsonProperty("updated_at")
    private LocalDateTime updated_at; //: "2025-05-06T19:14:14.000000Z"

}
