
package ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia;

import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.patronCriteria.CriterioAND;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.patronCriteria.CriterioNOT;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.patronCriteria.CriterioOR;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

public interface CriterioDePertenencia {
    boolean cumpleCriterio(Hecho unHecho);

    // Los metodos que tienen default son conocidos por todas las clases que implementan la interfaz
    // y no es necesario que las overrideen como el cumpleCriterio

    default CriterioDePertenencia and(CriterioDePertenencia otroCriterio) {
        return new CriterioAND(this, otroCriterio);
    }

    default CriterioDePertenencia or(CriterioDePertenencia otroCriterio) {
        return new CriterioOR(this, otroCriterio);
    }

    default CriterioDePertenencia not() {
        return new CriterioNOT(this);
    }

}



