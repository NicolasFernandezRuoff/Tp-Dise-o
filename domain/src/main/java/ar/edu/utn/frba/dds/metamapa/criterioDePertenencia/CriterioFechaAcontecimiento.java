<<<<<<< HEAD:domain/src/main/java/ar/edu/utn/frba/dds/metamapa/criterioDePertenencia/CriterioFechaAcontecimiento.java
package ar.edu.utn.frba.dds.metamapa.criterioDePertenencia;
import ar.edu.utn.frba.dds.metamapa.hechos.Hecho;
=======
package ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
>>>>>>> origin/E2-Agregacion:domain/src/main/java/ar/edu/utn/frba/dds/MetaMapa/criterioDePertenencia/CriterioFechaAcontecimiento.java



import java.time.LocalDate;


public class CriterioFechaAcontecimiento implements CriterioDePertenencia {

    private final LocalDate fechaInicial;
    private final LocalDate fechaFinal;

    public CriterioFechaAcontecimiento(LocalDate fechaInicial, LocalDate fechaFinal) {
        this.fechaInicial = fechaInicial;
        this.fechaFinal = fechaFinal;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        LocalDate fechaAcontecimiento = unHecho.getFechaAcontecimiento();
        return fechaAcontecimiento.isAfter(fechaInicial) && fechaAcontecimiento.isBefore(fechaFinal);
    }
}