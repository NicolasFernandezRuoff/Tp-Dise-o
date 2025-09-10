package ar.edu.utn.frba.dds.metaMapa.models.Fuente;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FuenteDTOInput {
    private TipoFuente tipoFuente;
    private String url;
    private String apiKey;
}
