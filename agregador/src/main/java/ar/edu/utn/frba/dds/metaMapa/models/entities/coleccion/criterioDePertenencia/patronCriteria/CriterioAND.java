
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class CriterioAND extends CriterioDePertenencia {

    // Lo que hace el cascada es que si se está insertando este nuevo criterio y no tiene sus hijos criterio1 y criterio2
    // instanciados que los persista a continuación
    @ManyToOne(cascade = CascadeType.ALL)
    private CriterioDePertenencia criterio1;

    @ManyToOne(cascade = CascadeType.ALL)
    private CriterioDePertenencia criterio2;

    public CriterioAND(CriterioDePertenencia criterio1, CriterioDePertenencia criterio2) {
        this.criterio1 = criterio1;
        this.criterio2 = criterio2;
    }

    public CriterioAND() {}

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return criterio1.cumpleCriterio(unHecho) && criterio2.cumpleCriterio(unHecho);
    }

    @Override
    public String toTextoLegible(){
        return "(" + this.criterio1.toString() + "AND" + this.criterio2.toString() + ")";
    }
}