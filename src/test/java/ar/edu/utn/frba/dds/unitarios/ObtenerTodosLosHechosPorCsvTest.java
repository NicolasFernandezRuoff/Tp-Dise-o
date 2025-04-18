package ar.edu.utn.frba.dds.unitarios;

import ar.edu.utn.frba.dds.domain.fuentes.FuenteEstatica;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;


public class ObtenerTodosLosHechosPorCsvTest {
    private FuenteEstatica fuente;

    @BeforeEach
    public void setUp() {
        fuente = new FuenteEstatica();
        String path = "C:\\Users\\PC\\Desktop\\Progrmacion\\dienio\\2025-tpa-mi-no-grupo-20\\src\\main\\resources\\csv\\desastres_tecnologicos_argentina.csv";
        fuente.agregarDataset(path);
    }

    @Test
    @DisplayName("Se muestran en pantalla todos los hechos")
    public void muestraEnPantalla() {
        List<Hecho> hechos = fuente.obtenerHechos();
        for (Hecho h : hechos) {
            h.mostrar();
        }
    }


}
