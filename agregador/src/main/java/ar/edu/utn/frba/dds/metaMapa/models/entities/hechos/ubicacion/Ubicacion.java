package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion;

import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name="ubicacion")
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="calle", columnDefinition = "TEXT")
    private String calle;

    @Column(name="altura", columnDefinition = "TEXT")
    private String altura;

    @Column
    private String latitud;

    @Column
    private String longitud;

    @ManyToOne
    @JoinColumn(name="localidad_id", referencedColumnName = "id")
    private Localidad localidad;

    public Ubicacion(String latitud, String longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Ubicacion(String latitud, String longitud, String calle, Localidad localidad, String altura) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.calle = calle;
        this.altura = altura;
        this.localidad = localidad;
    }

}
