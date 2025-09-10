package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name="categoria")
public class Categoria {
    @Id
    private Long id;

    @Column(name="nombre")
    private String nombre;
}
