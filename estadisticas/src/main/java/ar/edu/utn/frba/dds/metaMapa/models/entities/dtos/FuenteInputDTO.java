package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Fuente;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FuenteInputDTO {
    @NotNull
    private Long id;

    public Fuente fromEntity() {
        return new Fuente(id);
    }
}
