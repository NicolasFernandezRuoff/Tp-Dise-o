
package FuenteDinamica;
import lombok.Getter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import fuentes.Fuente;
import hechos.Hecho;

import java.util.ArrayList;

// Probablemente la borremos por YAGNI
@Getter
public class FuenteDinamica extends Fuente {

    public FuenteDinamica() {
        hechos = new ArrayList<>();
    }

    public void agregarHecho(Hecho hecho) {
        hechos.add(hecho);
    }


}
