package ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FuenteDTO {
    @NotNull
    private Long id;
    private String path;
    @NotNull
    private OrigenHecho tipoFuente;
}
