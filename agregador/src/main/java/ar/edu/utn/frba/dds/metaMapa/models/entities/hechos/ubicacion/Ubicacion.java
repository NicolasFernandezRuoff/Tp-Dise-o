package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name="localidad", referencedColumnName = "id")
    private Localidad localidad;

    public Ubicacion(String latitud, String longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

}
