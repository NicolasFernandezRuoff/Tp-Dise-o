package ar.edu.utn.frba.dds.metamapa.Models.DTOs;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class HechoInputDTO {
   // private Integer idFuente;
   // private Integer idHecho;
    private String titulo;
    private String descripcion;
    private String categoria;
    private UbicacionDTO ubicacion;
    private List<String> etiquetas;

   // @JsonProperty("fechaAlta")
   // private LocalDateTime fechaAlta;

    // private String origen;

    @JsonProperty("fecha_hecho")
    private LocalDateTime fechaHecho;

    // private List<String> multimedia;
}