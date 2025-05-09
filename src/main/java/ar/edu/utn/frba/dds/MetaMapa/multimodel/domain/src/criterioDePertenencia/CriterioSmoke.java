package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.criterioDePertenencia;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;

public class CriterioSmoke implements CriterioDePertenencia {
    public boolean cumpleCriterio(Hecho unHecho) {
        return true;
    }
}
