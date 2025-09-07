package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class ColeccionInputDTO {
    
    @NotBlank(message = "El título es obligatorio")
    private String titulo;
    
    private String descripcion;

    private FiltrosDTO criterioDePertenencia;
    
    private AlgoritmoConsenso algoritmoConsenso;
    
    private List<FuenteInputDTO> fuentes;

}