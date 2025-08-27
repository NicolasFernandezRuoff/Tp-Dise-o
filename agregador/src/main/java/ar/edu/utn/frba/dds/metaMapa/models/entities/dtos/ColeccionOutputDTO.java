package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class ColeccionOutputDTO {
    private String id;
    private String titulo;
    private String descripcion;
    private AlgoritmoConsenso algoritmoConsenso;
    private List<Fuente> fuentes;
    private CriterioDePertenencia criterioDePertenencia;
} 