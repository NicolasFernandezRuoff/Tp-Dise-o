package src.hechos;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import src.exceptions.ObjetoNoNuloException;
import src.validadores.Validador;


public class Categoria {
    private final String descripcion;

    public Categoria(String descripcion) throws ObjetoNoNuloException {
        Validador.esNoNulo(Categoria.class, descripcion);
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

}
