package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Map;

@Entity
@Data
@DiscriminatorValue("TITULO")
public class CriterioTitulo extends CriterioDePertenencia {

    @Column
    private String titulo;

    public CriterioTitulo(String titulo) {
        this.titulo = titulo;
    }

    public CriterioTitulo() {}

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return titulo.equals(unHecho.getTitulo());
    }

    @Override
    public String toTextoLegible() {
        return "Criterio Titulo: " + titulo;
    }

    @Override
    public CriterioDTO toDTO() {
        CriterioDTO dto = new CriterioDTO();
        dto.setTitulo(titulo);
        return dto;
    }
}