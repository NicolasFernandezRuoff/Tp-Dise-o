package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FuenteOutputAgregador {

    @JsonProperty("idFuente")
    private Long id;

    @JsonProperty("origen")
    private String tipoFuente;

    private String path;
    private Long idExterno;
}