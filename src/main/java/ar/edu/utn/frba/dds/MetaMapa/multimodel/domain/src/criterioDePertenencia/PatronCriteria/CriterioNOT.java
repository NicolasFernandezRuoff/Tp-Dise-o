package src.criterioDePertenencia.PatronCriteria;

import src.criterioDePertenencia.CriterioDePertenencia;
import src.hechos.Hecho;

public class CriterioNOT implements CriterioDePertenencia {
    private final CriterioDePertenencia criterio;

    public CriterioNOT(CriterioDePertenencia criterio) {
        this.criterio = criterio;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return !criterio.cumpleCriterio(unHecho);
    }
    
}
