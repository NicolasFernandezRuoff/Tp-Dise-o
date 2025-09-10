package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AlgoritmoConsensoInputDTO {
    
    @NotNull(message = "El algoritmo de consenso es obligatorio")
    private AlgoritmoConsenso algoritmoConsenso;
} 