
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.patronCriteria.CriterioAND;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.patronCriteria.CriterioNOT;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.patronCriteria.CriterioOR;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Getter;


public abstract class Filtro {

    public abstract boolean cumpleFiltro(Hecho unHecho);
    public abstract String toTextoLegible();

    public Filtro and(Filtro otroFiltro) {
        return new CriterioAND(this, otroFiltro);
    }

    public Filtro or(Filtro otroFiltro) {
        return new CriterioOR(this, otroFiltro);
    }

    public Filtro not() {
        return new CriterioNOT(this);
    }

}



