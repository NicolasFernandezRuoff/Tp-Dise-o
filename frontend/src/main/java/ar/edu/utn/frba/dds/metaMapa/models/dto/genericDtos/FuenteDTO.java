package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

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
    private Long idFuente;
    private String origen;
}

