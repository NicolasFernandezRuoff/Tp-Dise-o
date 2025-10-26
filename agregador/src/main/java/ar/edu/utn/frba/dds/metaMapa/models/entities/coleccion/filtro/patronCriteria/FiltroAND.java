
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.Filtro;

public class FiltroAND extends Filtro {

    // Lo que hace el cascada es que si se está insertando este nuevo criterio y no tiene sus hijos criterio1 y criterio2
    // instanciados que los persista a continuación

    private Filtro criterio1;

    private Filtro criterio2;

    public FiltroAND(Filtro criterio1, Filtro criterio2) {
        this.criterio1 = criterio1;
        this.criterio2 = criterio2;
    }

    public FiltroAND() {}

    @Override
    public boolean cumpleFiltro(Hecho unHecho) {
        return criterio1.cumpleFiltro(unHecho) && criterio2.cumpleFiltro(unHecho);
    }

    @Override
    public String toTextoLegible(){
        return "(" + this.criterio1.toString() + "AND" + this.criterio2.toString() + ")";
    }
}