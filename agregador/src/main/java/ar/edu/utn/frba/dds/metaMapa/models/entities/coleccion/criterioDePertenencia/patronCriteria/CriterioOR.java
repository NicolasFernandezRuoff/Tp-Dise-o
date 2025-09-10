package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class CriterioOR extends CriterioDePertenencia {

    public CriterioOR(CriterioDePertenencia criterio1, CriterioDePertenencia criterio2) {
        this.criterio1 = criterio1;
        this.criterio2 = criterio2;
    }

    @ManyToOne(cascade = CascadeType.ALL)
    private CriterioDePertenencia criterio1;

    @ManyToOne(cascade = CascadeType.ALL)
    private CriterioDePertenencia criterio2;


    public CriterioOR() {}

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return criterio1.cumpleCriterio(unHecho) || criterio2.cumpleCriterio(unHecho);
    }

    @Override
    public String toTextoLegible(){
        return criterio1.toTextoLegible() + "or" + criterio2.toTextoLegible();
    }

}
