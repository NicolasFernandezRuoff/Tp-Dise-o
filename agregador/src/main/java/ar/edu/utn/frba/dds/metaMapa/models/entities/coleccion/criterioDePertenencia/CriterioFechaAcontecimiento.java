package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Entity
@DiscriminatorValue("FECHA_DE_ACONTECIMIENTO")
public class CriterioFechaAcontecimiento extends CriterioDePertenencia {

    public CriterioFechaAcontecimiento(LocalDateTime fechaInicial, LocalDateTime fechaFinal) {
        this.fechaInicial = fechaInicial;
        this.fechaFinal = fechaFinal;
    }

    @Column
    private LocalDateTime fechaInicial;

    @Column
    private LocalDateTime fechaFinal;

    public CriterioFechaAcontecimiento() {}


    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        LocalDateTime fechaAcontecimiento = unHecho.getFechaAcontecimiento();
        return fechaAcontecimiento.isAfter(fechaInicial) && fechaAcontecimiento.isBefore(fechaFinal);
    }

    @Override
    public String toTextoLegible() {
        return "Desde: " + fechaInicial + " hasta " + fechaFinal;
    }

    @Override
    public CriterioDTO toDTO() {
        CriterioDTO dto = new CriterioDTO();
        dto.setFechaInicio(fechaInicial.toString());
        dto.setFechaFin(fechaFinal.toString());
        return dto;
    }
}