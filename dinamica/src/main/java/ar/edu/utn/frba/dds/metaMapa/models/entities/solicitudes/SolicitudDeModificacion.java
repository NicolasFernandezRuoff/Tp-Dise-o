package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes;


import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.*;

@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "solicitud_de_modificacion")
public class SolicitudDeModificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSolicitud;

    @OneToOne
    @JoinColumn(name = "id_hecho")
    private Hecho idHecho;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_hecho_a_modificar")
    private HechoPropuesto hechoAModificar;

    @Enumerated (EnumType.STRING)
    @Column(name="estado_de_modificacion",nullable = false)
    private EstadoModificacion estado;
}
