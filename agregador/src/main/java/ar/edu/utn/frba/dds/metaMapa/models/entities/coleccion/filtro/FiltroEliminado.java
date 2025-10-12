package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.Filtro;
import jakarta.persistence.Entity;

@Entity
public class FiltroEliminado extends Filtro {

    @Override
    public boolean cumpleFiltro(Hecho hecho){
        return !hecho.isEliminado();
    }

    @Override
    public String toTextoLegible() {
        return "Criterio Eliminado";
    }
}
