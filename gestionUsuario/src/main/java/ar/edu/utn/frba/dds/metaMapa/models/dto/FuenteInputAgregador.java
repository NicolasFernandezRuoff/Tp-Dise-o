package ar.edu.utn.frba.dds.metaMapa.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuenteInputAgregador {
    private Long idFuente;
    private String origen;
    private String path;
}
