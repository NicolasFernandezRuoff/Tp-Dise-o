package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Provincia;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
public class EstadisticasHechosProvinciaCategorias {
    private long cantidadHechos;
    private Provincia provincia;
    private Categoria categoria;
    private LocalDateTime fechaElaboracion;
}
