
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name="criterio_not")
public class CriterioNOT extends CriterioDePertenencia {

    @Getter
    @OneToOne(fetch = FetchType.LAZY)
    private CriterioDePertenencia criterio;

    public CriterioNOT(CriterioDePertenencia criterio) {
        this.criterio = criterio;
    }

    public CriterioNOT() {}

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return !criterio.cumpleCriterio(unHecho);
    }

    @Override
    public String toTextoLegible(){
        return criterio.toTextoLegible();
    }
}
