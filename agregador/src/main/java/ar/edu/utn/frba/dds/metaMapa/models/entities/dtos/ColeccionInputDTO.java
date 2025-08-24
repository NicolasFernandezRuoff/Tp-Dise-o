package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.ConsensoAbsoluto;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.MayoriaSimple;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.MultiplesMenciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.SinConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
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

    private CriterioDePertenencia criterioDePertenencia;
    
    private AlgoritmoConsenso algoritmoConsenso;
    
    private List<FuenteDTO> fuentes;
    

} 