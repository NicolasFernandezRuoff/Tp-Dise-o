package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.criterioDePertenencia;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;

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