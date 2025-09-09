package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones;

import jakarta.persistence.*;
import lombok.*;

@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "ubicacion")
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUbicacion;

    @Column
    private String latitud;

    @Column
    private String longitud;

    @Column
    private Long altura;

    @Column
    private String calle;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "id_localidad")
    private Localidad localidad;
}
