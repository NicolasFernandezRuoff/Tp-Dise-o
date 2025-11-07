package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuenteInputAgregador {
    @JsonProperty("idFuente") // ToDo
    private Long idExterno;

    @JsonProperty("origen")
    private String  tipoFuente;

    private String path;
}
