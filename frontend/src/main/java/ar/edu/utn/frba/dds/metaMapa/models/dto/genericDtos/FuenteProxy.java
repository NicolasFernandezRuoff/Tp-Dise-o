package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import ar.edu.utn.frba.dds.metaMapa.models.enums.TipoFuente;
import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class FuenteProxy {
        private TipoFuente tipoFuente;
        private String url;
        private String apiKey;
}
