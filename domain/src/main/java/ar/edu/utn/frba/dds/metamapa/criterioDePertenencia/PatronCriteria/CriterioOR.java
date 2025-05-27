<<<<<<< HEAD:domain/src/main/java/ar/edu/utn/frba/dds/metamapa/criterioDePertenencia/PatronCriteria/CriterioOR.java
package ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.PatronCriteria;

import ar.edu.utn.frba.dds.metamapa.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metamapa.hechos.Hecho;
=======
package ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.PatronCriteria;
import ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
>>>>>>> origin/E2-Agregacion:domain/src/main/java/ar/edu/utn/frba/dds/MetaMapa/criterioDePertenencia/PatronCriteria/CriterioOR.java


public class CriterioOR implements CriterioDePertenencia {
    private final CriterioDePertenencia criterio1;
    private final CriterioDePertenencia criterio2;

    public CriterioOR(CriterioDePertenencia criterio1, CriterioDePertenencia criterio2) {
        this.criterio1 = criterio1;
        this.criterio2 = criterio2;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return criterio1.cumpleCriterio(unHecho) || criterio2.cumpleCriterio(unHecho);
    }
}
