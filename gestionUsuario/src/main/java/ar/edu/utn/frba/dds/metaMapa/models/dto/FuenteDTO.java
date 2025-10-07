package ar.edu.utn.frba.dds.metaMapa.models.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class FuenteDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long idExterno;
    @NotNull
    private String tipoFuente;
    @NotNull
    private String path;
}

