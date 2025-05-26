package ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.PatronCriteria;

import ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metamapa.hechos.Hecho;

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
