package ar.edu.utn.frba.dds.metaMapa.models.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class FuenteDTO {
    private Long id;
    private Long idExterno;
    private String tipoFuente;
    private String path;
    private String apiKey;
}

