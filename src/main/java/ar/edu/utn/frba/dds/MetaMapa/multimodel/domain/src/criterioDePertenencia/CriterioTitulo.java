package criterioDePertenencia;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import hechos.Hecho;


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