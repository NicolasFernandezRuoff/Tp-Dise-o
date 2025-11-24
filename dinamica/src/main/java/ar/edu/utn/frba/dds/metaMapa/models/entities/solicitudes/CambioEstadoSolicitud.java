package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "cambio_Estado_Solicid")
public class CambioEstadoSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long idAdministrador;

    @ManyToOne
    @JoinColumn(name = "solicitud_id", referencedColumnName = "id")
    private SolicitudDeModificacion solicitud;

    @Enumerated (EnumType.STRING)
    @Column(name="estado_de_modificacion",nullable = false)
    private EstadoModificacion estado;

    @Column(name="fecha")
    private LocalDateTime fecha;



}
