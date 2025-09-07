package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones;


import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "localidad")
public class Localidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLocalidad;


    @Column
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "id_municipio")
    private Municipio Municipio;
}