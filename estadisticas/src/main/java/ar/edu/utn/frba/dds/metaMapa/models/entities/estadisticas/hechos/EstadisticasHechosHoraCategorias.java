package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos;


import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
public class EstadisticasHechosHoraCategorias {
    private int hora;
    private Categoria categoria;
    private long cantidadHechos;
    private LocalDateTime fechaElaboracion;
}
