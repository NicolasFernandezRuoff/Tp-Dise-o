package src.criterioDePertenencia;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import src.hechos.Hecho;


public class CriterioSmoke implements CriterioDePertenencia {
    public boolean cumpleCriterio(Hecho unHecho) {
        return true;
    }
}
