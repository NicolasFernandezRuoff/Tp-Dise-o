package src.fuentes;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;
import lombok.Getter;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@Getter
@SpringBootApplication
public abstract class Fuente {
    protected List<Hecho> hechos;

    public void cargarHechos() { }

    public List<Hecho> obtenerHechos() {
        return hechos.stream().filter(hecho -> !hecho.isEliminado()).toList();
    }
}