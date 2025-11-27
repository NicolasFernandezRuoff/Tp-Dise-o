package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Builder
@Data
@ToString
public class ColeccionOutputDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private AlgoritmoConsenso algoritmoConsenso;
    private List<FuenteOutputDTO> fuentes;
    private List<CriterioDTO> criterioDePertenencia;
    
    public String getNombreAlgoritmoConsenso() {
        return algoritmoConsenso != null ? algoritmoConsenso.name() : "SIN_CONSENSO";
    }
} 