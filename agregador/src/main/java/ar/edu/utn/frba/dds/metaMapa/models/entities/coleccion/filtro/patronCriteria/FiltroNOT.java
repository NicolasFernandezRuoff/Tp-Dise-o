
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.patronCriteria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.Filtro;


public class FiltroNOT extends Filtro {

    private Filtro criterio;

    public FiltroNOT(Filtro criterio) {
        this.criterio = criterio;
    }

    public FiltroNOT() {}

    @Override
    public boolean cumpleFiltro(Hecho unHecho) {
        return !criterio.cumpleFiltro(unHecho);
    }

    @Override
    public String toTextoLegible(){
        return criterio.toTextoLegible();
    }
}
