<<<<<<< HEAD:domain/src/main/java/ar/edu/utn/frba/dds/metamapa/criterioDePertenencia/CriterioDePertenencia.java
package ar.edu.utn.frba.dds.metamapa.criterioDePertenencia;

import ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.PatronCriteria.CriterioAND;
import ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.PatronCriteria.CriterioNOT;
import ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.PatronCriteria.CriterioOR;
import ar.edu.utn.frba.dds.metamapa.hechos.Hecho;
=======
package ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia;

import ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.PatronCriteria.CriterioAND;
import ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.PatronCriteria.CriterioNOT;
import ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.PatronCriteria.CriterioOR;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
>>>>>>> origin/E2-Agregacion:domain/src/main/java/ar/edu/utn/frba/dds/MetaMapa/criterioDePertenencia/CriterioDePertenencia.java


public interface CriterioDePertenencia {
    boolean cumpleCriterio(Hecho unHecho);
    // Los metodos que tienen default son conocidos por todas las clases que implementan la interfaz
    // y no es necesario que las overrideen como el cumpleCriterio
    default CriterioDePertenencia and(CriterioDePertenencia otroCriterio){
        return new CriterioAND(this, otroCriterio);
    }

    default CriterioDePertenencia or(CriterioDePertenencia otroCriterio){
        return new CriterioOR(this, otroCriterio);
    }

    default CriterioDePertenencia not(){
        return new CriterioNOT(this);
    }

}