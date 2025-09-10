package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class FuenteInputDTO {
    @JsonProperty("idFuente")
    private Long idExterno;

    @JsonProperty("origen")
    private OrigenHecho tipoFuente;

    private String path;
}
