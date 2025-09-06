package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

public class CriterioEliminado implements CriterioDePertenencia{

    @Override
    public boolean cumpleCriterio(Hecho hecho){
        return !hecho.isEliminado();
    }

    @Override
    public String toString() {
        return "Criterio Eliminado";
    }
}
