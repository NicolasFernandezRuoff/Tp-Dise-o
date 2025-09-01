package ar.edu.utn.frba.dds.metaMapa.models.mapper.dto;


import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class ColeccionOutputDTO {
    private String fuente;
    private String titulo;
    private String descpriccion;
    private String criterioPertenencia;
    private List<HechoDTO> hechos;
    // No creo que haga falta exponer el administrador y el criterio de pertenencia
}