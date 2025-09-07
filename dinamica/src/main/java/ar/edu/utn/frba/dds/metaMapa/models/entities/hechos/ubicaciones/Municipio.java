package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones;


import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "municipio")
public class Municipio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMunicipio;


    @Column
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "id_provincia")
    private Provincia Provincia;
}