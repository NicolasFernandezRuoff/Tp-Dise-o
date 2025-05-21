package ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Categoria;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;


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