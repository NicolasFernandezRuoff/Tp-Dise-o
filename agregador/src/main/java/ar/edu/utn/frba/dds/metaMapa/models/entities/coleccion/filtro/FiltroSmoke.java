package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.Filtro;


public class FiltroSmoke extends Filtro {

    @Override
    public boolean cumpleFiltro(Hecho unHecho) {
        return true;
    }

    @Override
    public String toTextoLegible() {
        return "CriterioSmoke";
    }
}
