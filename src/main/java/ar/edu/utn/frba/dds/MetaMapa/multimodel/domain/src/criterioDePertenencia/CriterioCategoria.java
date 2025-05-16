package criterioDePertenencia;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import hechos.Categoria;
import hechos.Hecho;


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