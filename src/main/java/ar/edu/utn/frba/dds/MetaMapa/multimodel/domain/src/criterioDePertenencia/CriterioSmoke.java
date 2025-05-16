package criterioDePertenencia;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import hechos.Hecho;


public class CriterioSmoke implements CriterioDePertenencia {
    public boolean cumpleCriterio(Hecho unHecho) {
        return true;
    }
}
