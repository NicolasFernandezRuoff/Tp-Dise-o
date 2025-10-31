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

    @Column(name="calleAltura", columnDefinition = "TEXT")
    private String calleAltura;

    @Column
    private String latitud;

    @Column
    private String longitud;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name="localidad_id", referencedColumnName = "id")
    private Localidad localidad;

    public Ubicacion(String latitud, String longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Ubicacion(String latitud, String longitud, String calleAltura, Localidad localidad) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.calleAltura = calleAltura;
        this.localidad = localidad;
    }

}
