package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Optional;

@Entity
@Data
@DiscriminatorValue("CATEGORÍA")
public class CriterioCategoria extends CriterioDePertenencia {

    public CriterioCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    @ManyToOne
    @JoinColumn(name = "categoria_id", referencedColumnName = "id")
    private Categoria categoria;

    public CriterioCategoria() {}

    @Override
    public boolean cumpleCriterio(Hecho hecho) {
        Categoria categoriaHecho = hecho.getCategoria();
        return this.categoria.equals(categoriaHecho);
    }

    @Override
    public String toTextoLegible(){
        return categoria.toString();
    }

    @Override
    public CriterioDTO toDTO() {
        CriterioDTO dto = new CriterioDTO();
        dto.setCategoria(categoria.getDescripcion());
        return dto;
    }
}