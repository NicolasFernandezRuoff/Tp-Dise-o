<<<<<<< HEAD:domain/src/main/java/ar/edu/utn/frba/dds/metamapa/criterioDePertenencia/PatronCriteria/CriterioNOT.java
package ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.PatronCriteria;

import ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metamapa.hechos.Hecho;
=======
package ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.PatronCriteria;
import ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
>>>>>>> origin/E2-Agregacion:domain/src/main/java/ar/edu/utn/frba/dds/MetaMapa/criterioDePertenencia/PatronCriteria/CriterioNOT.java

public class CriterioNOT implements CriterioDePertenencia {
    private final CriterioDePertenencia criterio;

    public CriterioNOT(CriterioDePertenencia criterio) {
        this.criterio = criterio;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return !criterio.cumpleCriterio(unHecho);
    }
    
}
