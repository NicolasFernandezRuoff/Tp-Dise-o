package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Provincia;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Entity
@Table(name="estadistica_hechos_provincia_categorias")
public class EstadisticasHechosProvinciaCategorias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre_provincia")
    private String nombreProvincia;

    @Column(name="nombre_categoria")
    private String nombreCategoria;

    @Column(name="cantidad_hechos")
    private long cantidadHechos;

    @Column(name="fecha_estadistica")
    private LocalDateTime fechaElaboracion;
}
