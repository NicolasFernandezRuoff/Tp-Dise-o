package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name="estadistica_solicitudes_spam")
public class EstadisticasSolicitudesSpam implements IEstadistica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="cantidad_spam")
    private long cantidadSpam;

    @Column(name="cantidad_total")
    private long cantidadSolicitudes;

    @Column(name="fecha_estadistica")
    private LocalDateTime fechaElaboracion;

    @Override
    public List<Object> getValues() {
        return List.of(cantidadSpam, cantidadSolicitudes, fechaElaboracion);
    }
}
