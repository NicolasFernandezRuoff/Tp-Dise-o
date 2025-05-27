package ar.edu.utn.frba.dds.metaMapa.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.hechos.Hecho;

import java.time.LocalDate;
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
}