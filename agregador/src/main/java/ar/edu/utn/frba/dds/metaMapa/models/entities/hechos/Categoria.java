package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "descripcion", columnDefinition = "TEXT", unique = true)
    private String descripcion;

    @Transient
    private String nombre;


    public Categoria(String descripcion) {
        this.descripcion = descripcion;
    }
}
