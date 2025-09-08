
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class CriterioNOT extends CriterioDePertenencia {

    @ManyToOne(cascade = CascadeType.ALL)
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
