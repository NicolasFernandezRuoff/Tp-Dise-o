package ar.edu.utn.frba.dds.metaMapa.models.dto;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Builder
@Data
@ToString
public class ColeccionDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String algoritmoConsenso;
    private List<FuenteDTO> fuentes;
    private List<HechoInputDTO> hechosPorColeccion;
    private String criterioDePertenencia;
    private String imagen;
    private String categoria;
}
