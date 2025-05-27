<<<<<<< HEAD:domain/src/main/java/ar/edu/utn/frba/dds/metamapa/criterioDePertenencia/CriterioTitulo.java
package ar.edu.utn.frba.dds.metamapa.criterioDePertenencia;

import ar.edu.utn.frba.dds.metamapa.hechos.Hecho;
=======
package ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
>>>>>>> origin/E2-Agregacion:domain/src/main/java/ar/edu/utn/frba/dds/MetaMapa/criterioDePertenencia/CriterioTitulo.java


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