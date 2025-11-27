package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AlgoritmoConsensoOutputDTO {
    private String nombre;
}
