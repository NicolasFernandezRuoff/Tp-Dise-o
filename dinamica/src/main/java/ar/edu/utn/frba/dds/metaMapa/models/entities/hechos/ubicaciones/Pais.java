package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones;

import jakarta.persistence.*;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "pais")
public class Pais {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pais_id;

    @Column
    private String nombre;
}
