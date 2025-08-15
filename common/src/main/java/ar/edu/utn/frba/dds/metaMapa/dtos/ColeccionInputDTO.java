package ar.edu.utn.frba.dds.metaMapa.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.ConsensoAbsoluto;
import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.MayoriaSimple;
import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.MultiplesMenciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.SinConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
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
    
    private AlgoritmoConsenso algoritmoConsenso;
    
    private List<FuenteDTO> fuentes;
    
    public IAlgoritmoConsenso getAlgoritmoConsensoEnum() {
        if (algoritmoConsenso == null) {
            return new SinConsenso();
        }
        
        return switch (algoritmoConsenso) {
            case MULTIPLES_MENCIONES -> new MultiplesMenciones();
            case MAYORIA_SIMPLE -> new MayoriaSimple();
            case CONSENSO_ABSOLUTO -> new ConsensoAbsoluto();
            case SIN_CONSENSO -> new SinConsenso();
        };
    }
} 