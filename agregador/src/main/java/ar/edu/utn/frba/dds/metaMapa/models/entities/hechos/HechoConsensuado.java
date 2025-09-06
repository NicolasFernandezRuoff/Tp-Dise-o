package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="hecho_consensuado")
public class HechoConsensuado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="id_hecho", referencedColumnName = "id")
    private Hecho hecho;

    @ManyToOne
    @JoinColumn(name="id_coleccion", referencedColumnName = "id")
    private Coleccion coleccion;

}
