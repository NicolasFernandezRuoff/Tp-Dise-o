package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class CriterioDTO {
    private String categoria;
    private String titulo;
    private String fechaInicio;
    private String fechaFin;
    private String latitud;
    private String longitud;
}
