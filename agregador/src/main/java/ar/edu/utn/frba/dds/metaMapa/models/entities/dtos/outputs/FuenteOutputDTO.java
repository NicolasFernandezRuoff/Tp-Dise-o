package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class FuenteOutputDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long idExterno;
    @NotNull
    private OrigenHecho tipoFuente;
    @NotNull
    private String path;
}
