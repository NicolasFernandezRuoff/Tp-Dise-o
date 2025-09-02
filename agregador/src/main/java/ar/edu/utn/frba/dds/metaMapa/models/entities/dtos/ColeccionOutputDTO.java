package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Builder
@Data
@ToString
public class ColeccionOutputDTO {
    private String id;
    private String titulo;
    private String descripcion;
    private AlgoritmoConsenso algoritmoConsenso;
    private List<FuenteDTO> fuentes;
    private String criterioDePertenencia;
} 