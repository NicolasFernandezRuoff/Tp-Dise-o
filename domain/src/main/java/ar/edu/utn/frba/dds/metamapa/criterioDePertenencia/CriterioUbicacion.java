<<<<<<< HEAD:domain/src/main/java/ar/edu/utn/frba/dds/metamapa/criterioDePertenencia/CriterioUbicacion.java
package ar.edu.utn.frba.dds.metamapa.criterioDePertenencia;

import ar.edu.utn.frba.dds.metamapa.hechos.Hecho;
import ar.edu.utn.frba.dds.metamapa.hechos.Ubicacion;
=======
package ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Ubicacion;
>>>>>>> origin/E2-Agregacion:domain/src/main/java/ar/edu/utn/frba/dds/MetaMapa/criterioDePertenencia/CriterioUbicacion.java

import java.util.Objects;


public class CriterioUbicacion implements CriterioDePertenencia {
    private final Ubicacion ubicacion;

    public CriterioUbicacion(Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return (Objects.equals(unHecho.getUbicacion().getLongitud(), this.ubicacion.getLongitud())) &&
                (Objects.equals(unHecho.getUbicacion().getLatitud(), this.ubicacion.getLatitud()));
    }
}