package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;


public class CriterioSmoke implements CriterioDePertenencia {
    public boolean cumpleCriterio(Hecho unHecho) {
        return true;
    }

    @Override
    public String toString() {
        return "CriterioSmoke";
    }
}
