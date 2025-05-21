package fuenteDinamica;

import ar.edu.utn.frba.dds.MetaMapa.fuentes.Fuente;
import lombok.Getter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.List;

import java.util.ArrayList;

// Probablemente la borremos por YAGNI
@Getter
public class FuenteDinamica implements Fuente {

    public FuenteDinamica() {
    }

//    @Override
//    public void cargarHechos() {
//
//    }
//
//    @Override
//    public List<Hecho> obtenerHechos() {
//        return List.of();
//    }
}
