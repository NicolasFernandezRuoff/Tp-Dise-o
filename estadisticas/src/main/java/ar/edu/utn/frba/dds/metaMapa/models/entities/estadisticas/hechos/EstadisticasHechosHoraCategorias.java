package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos;


import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Entity
@Table(name="estadistica_hechos_hora_categoria")
public class EstadisticasHechosHoraCategorias implements IEstadistica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="hora")
    private int hora;

    @ManyToOne
    @JoinColumn(name="id_categoria", referencedColumnName = "id")
    private Categoria categoria;

    @Column(name="cantidad_hechos")
    private long cantidadHechos;

    @Column(name="fecha_estadistica")
    private LocalDateTime fechaElaboracion;

    @Override
    public List<Object> getValues() {
        // Orden debe coincidir con getHeaders(): hora, categoria, cantidadHechos, fechaElaboracion (sin id)
        return List.of(
                hora,
                categoria != null ? categoria.getNombre() : "",
                cantidadHechos,
                fechaElaboracion
        );
    }
}
