package ar.edu.utn.frba.dds.metaMapa.models.dtos;

import java.util.List;

public class ColeccionesOutputDTO {
    private String fuente;
    private String titulo;
    private String descpriccion;
    private String criterioPertenencia;
    private List<HechoOutputDTO> hechos;
    // No creo que haga falta exponer el administrador y el criterio de pertenencia
}
