package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Builder
@Data
@ToString
public class ColeccionInputDTO {
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;
    
    private String descripcion;

    private List<CriterioDTO> criterioDePertenencia;
    
    private AlgoritmoConsenso algoritmoConsenso;
    
    private List<FuenteInputDTO> fuentes;

}