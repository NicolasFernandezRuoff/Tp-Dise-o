package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;


public class CriterioCurado implements CriterioDePertenencia {

    @Override
    public boolean cumpleCriterio(Hecho hecho) {
        return hecho.isConsensuado();
    }
    
}
