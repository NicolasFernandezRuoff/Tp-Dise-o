package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones;


import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "provincia")
public class Provincia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProvincia;


    @Column
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "id_pais")
    private Pais Pais;
}
