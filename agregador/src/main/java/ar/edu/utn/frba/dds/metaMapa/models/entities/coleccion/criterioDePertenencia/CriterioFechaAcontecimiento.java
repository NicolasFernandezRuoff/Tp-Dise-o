package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.time.LocalDateTime;


public class CriterioFechaAcontecimiento implements CriterioDePertenencia {

    private final LocalDateTime fechaInicial;
    private final LocalDateTime fechaFinal;

    public CriterioFechaAcontecimiento(LocalDateTime fechaInicial, LocalDateTime fechaFinal) {
        this.fechaInicial = fechaInicial;
        this.fechaFinal = fechaFinal;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        LocalDateTime fechaAcontecimiento = unHecho.getFechaAcontecimiento();
        return fechaAcontecimiento.isAfter(fechaInicial) && fechaAcontecimiento.isBefore(fechaFinal);
    }

    @Override
    public String toString() {
        return "Desde: " + fechaInicial + " hasta " + fechaFinal;
    }
}