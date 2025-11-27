package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Fuente;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true) // Ignora campos como idExterno, tipoFuente, path que no necesitamos
public class FuenteInputDTO {
    @JsonProperty("id")
    private Long id; // Solo necesitamos el ID para identificar la fuente en las estadísticas

    public Fuente fromEntity() {
        return new Fuente(id);
    }
}
