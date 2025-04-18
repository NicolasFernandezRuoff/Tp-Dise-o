package ar.edu.utn.frba.dds.domain.criterioDePertenencia;

import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;

public class CriterioCategoria implements CriterioDePertenencia {
    private final Categoria categoria;

    public CriterioCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return categoria.getDescripcion().equals(unHecho.getCategoria().getDescripcion());
    }
}