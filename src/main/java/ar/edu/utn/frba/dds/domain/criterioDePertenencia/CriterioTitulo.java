package ar.edu.utn.frba.dds.domain.criterioDePertenencia;

import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;

public class CriterioTitulo implements CriterioDePertenencia {
    private final String titulo;

    public CriterioTitulo(String titulo) {
        this.titulo = titulo;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return titulo.equals(unHecho.getTitulo());
    }

}