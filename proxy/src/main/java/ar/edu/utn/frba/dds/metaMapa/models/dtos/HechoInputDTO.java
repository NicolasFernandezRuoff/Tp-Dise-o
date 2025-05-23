package ar.edu.utn.frba.dds.metaMapa.models.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class HechoInputDTO {
    private Integer id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private String latitud;
    private String longitud;

    //Esto sirve para que se recastee de una como localDateTime para respetar el tipo del JSON
    @JsonProperty("fecha_hecho")
    private LocalDateTime fechaHecho;

    // Opcional ya que en fuente estatica no lo uso
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}
