package src.criterioDePertenencia;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import src.hechos.Categoria;
import src.hechos.Hecho;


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