package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;

import java.util.Map;

@Entity
@DiscriminatorColumn(name="TITULO")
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
}