package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Builder
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FuenteInputDTO {
    @JsonProperty("idFuente") // ToDo
    private Long idExterno;

    @JsonProperty("origen")
    private OrigenHecho tipoFuente;

    private String path;
}
