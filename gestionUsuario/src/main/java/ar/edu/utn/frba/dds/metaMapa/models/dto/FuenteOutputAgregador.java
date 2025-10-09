package ar.edu.utn.frba.dds.metaMapa.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuenteOutputAgregador {

    @JsonProperty("idFuente")
    private Long idFuente;

    @JsonProperty("origen")
    private String origen;

    private String path;
}