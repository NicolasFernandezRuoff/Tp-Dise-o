package ar.edu.utn.frba.dds.metamapa.Models.entities.FuenteDinamica;

import ar.edu.utn.frba.dds.MetaMapa.fuentes.Fuente;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import lombok.Getter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.List;

import java.util.ArrayList;

// Probablemente la borremos por YAGNI
@Getter
public class FuenteDinamica implements Fuente {
//TODO, ver como solusionamos el tema de las collecciones (el metodo obtenerHechos())
    @Override
    public List<Hecho> obtenerHechos() {
        return List.of();
    }
}
