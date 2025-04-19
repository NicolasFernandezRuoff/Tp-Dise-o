package ar.edu.utn.frba.dds.unitarios;

import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioFechaAcontecimiento;
import ar.edu.utn.frba.dds.domain.fuentes.FuenteEstatica;
import ar.edu.utn.frba.dds.domain.hechos.Coleccion;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

public class Escenario2 {

    private FuenteEstatica unaFuente;

    private Coleccion unaColeccion;

    @BeforeEach
    public void init() {
        unaFuente = new FuenteEstatica();
        String path = "D:\\FACUNDO\\UTN\\2025\\Diseño de Sistemas de Informacion\\2025-tpa-mi-no-grupo-20\\src\\main\\resources\\csv\\desastres_tecnologicos_argentina.csv";
        unaFuente.agregarDataset(path);

        unaColeccion = new Coleccion("Coleccion Prueba", "Esto es una prueba"); // Sin criterios asociodos
        unaColeccion.setFuente(unaFuente);
    }
    @Test
    @DisplayName("Como persona administradora, deseo poder importar hechos desde un archivo CSV")
    public void importarHechos() {
        List<Hecho> hechosDeFuente = unaFuente.obtenerHechos();
        hechosDeFuente.stream().forEach(hecho -> hecho.mostrar());
    }
}
