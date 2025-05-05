package ar.edu.utn.frba.dds.domain.criterioDePertenencia;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

public class CriterioSmoke implements CriterioDePertenencia {
    public boolean cumpleCriterio(Hecho unHecho) {
        return true;
    }
}
