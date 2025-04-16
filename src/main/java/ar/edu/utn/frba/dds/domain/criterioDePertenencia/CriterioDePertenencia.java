package ar.edu.utn.frba.dds.domain.criterioDePertenencia;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

public interface CriterioDePertenencia {
    public boolean cumpleCriterio(Hecho unHecho);
}