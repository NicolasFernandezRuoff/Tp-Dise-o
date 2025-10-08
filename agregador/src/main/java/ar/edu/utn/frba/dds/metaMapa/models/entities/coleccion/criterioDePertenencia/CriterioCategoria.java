package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;

@Entity
@Table(name="criterio_categoria")
public class CriterioCategoria extends CriterioDePertenencia {

    public CriterioCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "id", nullable = false)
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
}