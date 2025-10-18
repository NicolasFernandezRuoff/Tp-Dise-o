
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.patronCriteria.FiltroAND;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.patronCriteria.FiltroOR;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.patronCriteria.FiltroNOT;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Getter;


public abstract class Filtro {

    public abstract boolean cumpleFiltro(Hecho unHecho);
    public abstract String toTextoLegible();

    public Filtro and(Filtro otroFiltro) {
        return new FiltroAND(this, otroFiltro);
    }

    public Filtro or(Filtro otroFiltro) {
        return new FiltroOR(this, otroFiltro);
    }

    public Filtro not() {
        return new FiltroNOT(this);
    }

}



