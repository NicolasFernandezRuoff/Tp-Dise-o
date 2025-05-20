package fuenteDinamica;

import lombok.Getter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import fuentes.Fuente;
import hechos.Hecho;
import java.util.List;

import java.util.ArrayList;

// Probablemente la borremos por YAGNI
@Getter
public class FuenteDinamica implements Fuente {

    public FuenteDinamica() {
    }

    @Override
    public void cargarHechos() {

    }

    @Override
    public List<Hecho> obtenerHechos() {
        return List.of();
    }
}
