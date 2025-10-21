package ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;


@Setter
@Getter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name="categoria")
public class Categoria {
    @Id
    private Long id;

    @Column(name="nombre")
    private String nombre;

    // Constructor adicional para deserialización JSON
    @JsonCreator
    public Categoria(@JsonProperty("nombre") String nombre) {
        this.nombre = nombre;
        this.id = null; // Se asignará cuando se persista
    }

}
