package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;


import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCategoria;

    @Column(unique = true)
    private String descripcion;

    public Categoria(String descripcion) {
        this.descripcion = descripcion;
    }
}
