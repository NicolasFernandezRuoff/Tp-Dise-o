package criterioDePertenencia;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import criterioDePertenencia.PatronCriteria.CriterioAND;
import criterioDePertenencia.PatronCriteria.CriterioNOT;
import criterioDePertenencia.PatronCriteria.CriterioOR;
import hechos.Hecho;


public interface CriterioDePertenencia {
    public boolean cumpleCriterio(Hecho unHecho);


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