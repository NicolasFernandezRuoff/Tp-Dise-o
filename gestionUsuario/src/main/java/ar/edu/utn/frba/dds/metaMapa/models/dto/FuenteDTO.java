package ar.edu.utn.frba.dds.metaMapa.models.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FuenteDTO {
    private Long idExterno;
    private String tipoFuente;
    private String path;
    private String apiKey;
}

