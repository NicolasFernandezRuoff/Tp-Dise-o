package ar.edu.utn.frba.dds.metaMapa.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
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
    private List<HechoDTO> hechos;
    
    public static ColeccionOutputDTO fromColeccion(Coleccion coleccion) {
        return ColeccionOutputDTO.builder()
                .id(coleccion.getId())
                .titulo(coleccion.getTitulo())
                .descripcion(coleccion.getDescripcion())
                .algoritmoConsenso(coleccion.getAlgoritmoConsenso() != null ? 
                        AlgoritmoConsenso.valueOf(coleccion.getAlgoritmoConsenso().getNombre()) : 
                        AlgoritmoConsenso.SIN_CONSENSO)
                .fuentes(coleccion.getFuentes())
                .build();
    }
} 