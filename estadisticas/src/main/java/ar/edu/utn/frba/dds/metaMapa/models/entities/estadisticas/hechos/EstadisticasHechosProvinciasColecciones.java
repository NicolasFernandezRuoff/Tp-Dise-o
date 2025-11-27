package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Entity
@Table(name="estadistica_hechos_provincia_coleccion")
public class EstadisticasHechosProvinciasColecciones implements IEstadistica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="id_coleccion", referencedColumnName = "id")
    private Coleccion coleccion;

    @Column(name="nombre_provincia")
    private String nombreProvincia;

    @Column(name="cantidad_hechos")
    private long cantidadHechos;

    @Column(name="fecha_estadistica")
    private LocalDateTime fechaElaboracion;

    @Override
    public List<Object> getValues() {
        // Orden debe coincidir con getHeaders(): coleccion, nombreProvincia, cantidadHechos, fechaElaboracion (sin id)
        return List.of(
                coleccion != null ? coleccion.getTitulo() : "",
                nombreProvincia,
                cantidadHechos,
                fechaElaboracion
        );
    }
}
