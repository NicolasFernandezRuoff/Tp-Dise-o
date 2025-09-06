
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

public class CriterioAND implements CriterioDePertenencia {
    private final CriterioDePertenencia criterio1;
    private final CriterioDePertenencia criterio2;

    public CriterioAND(CriterioDePertenencia criterio1, CriterioDePertenencia criterio2) {
        this.criterio1 = criterio1;
        this.criterio2 = criterio2;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return criterio1.cumpleCriterio(unHecho) && criterio2.cumpleCriterio(unHecho);
    }

    @Override
    public String toString(){
        return "(" + this.criterio1.toString() + "AND" + this.criterio2.toString() + ")";
    }
}