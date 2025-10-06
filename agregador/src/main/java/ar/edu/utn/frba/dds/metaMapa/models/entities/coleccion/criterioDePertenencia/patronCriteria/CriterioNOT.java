
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;

@Entity
@Table(name="criterio_not")
public class CriterioNOT extends CriterioDePertenencia {

    @OneToOne(fetch = FetchType.LAZY) // cascade = CascadeType.ALL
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
