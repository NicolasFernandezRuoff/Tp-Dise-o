package ar.edu.utn.frba.dds.metaMapa.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FuenteProxy {
        private String tipoFuente;
        private String url;
        private String apiKey;
}
