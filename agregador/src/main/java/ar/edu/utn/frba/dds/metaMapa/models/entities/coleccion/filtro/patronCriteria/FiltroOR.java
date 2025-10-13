package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.Filtro;
public class FiltroOR extends Filtro {

    public FiltroOR(Filtro criterio1, Filtro criterio2) {
        this.criterio1 = criterio1;
        this.criterio2 = criterio2;
    }

    private Filtro criterio1;

    private Filtro criterio2;


    public FiltroOR() {}

    @Override
    public boolean cumpleFiltro(Hecho unHecho) {
        return criterio1.cumpleFiltro(unHecho) || criterio2.cumpleFiltro(unHecho);
    }

    @Override
    public String toTextoLegible(){
        return criterio1.toTextoLegible() + "or" + criterio2.toTextoLegible();
    }

}
