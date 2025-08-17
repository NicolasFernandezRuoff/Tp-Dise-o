package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FuenteDTO {
    @NotNull
    private Long id;
    //@Pattern(regexp = "\\w+/\\w+/\\w+/", message = "¡La URI es inválida!")
    private String path;
    @NotNull
    private OrigenHecho tipoFuente;
}
