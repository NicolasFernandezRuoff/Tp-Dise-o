package ar.edu.utn.frba.dds.metaMapa.models.entities.personas;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "administrador")
public class Administrador { // Por TRAZABILIDAD

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long admin_id;

    @Column
    private String nombre;
    @Column
    private String apellido;

}