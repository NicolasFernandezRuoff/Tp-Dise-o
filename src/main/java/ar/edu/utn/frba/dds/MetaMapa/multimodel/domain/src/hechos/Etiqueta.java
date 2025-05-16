package src.hechos;

import lombok.Setter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import src.exceptions.ObjetoNoNuloException;
import src.validadores.Validador;
import lombok.Getter;


@Getter
public class Etiqueta {
    private final String nombreDeEtiqueta;

    public Etiqueta(String nombreDeEtiqueta) throws ObjetoNoNuloException {
        Validador.esNoNulo(Etiqueta.class, nombreDeEtiqueta);
        this.nombreDeEtiqueta = nombreDeEtiqueta;
    }
}
