package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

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

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Categoria(String descripcion) {
        this.descripcion = descripcion;
    }
}
