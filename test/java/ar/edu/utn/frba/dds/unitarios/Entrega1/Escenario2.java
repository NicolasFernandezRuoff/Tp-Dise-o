package ar.edu.utn.frba.dds.unitarios.Entrega1;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src.FuenteEstatica;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src.Lector.LectorArchivoStrategy;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src.Lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Coleccion;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.personas.Administrador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

public class Escenario2 {

    private FuenteEstatica unaFuente;

    private Coleccion unaColeccion;

    private Administrador administrador;


    @BeforeEach
    public void init()
    throws CampoObligatorioException, ArchivoInvalidoException, ObjetoNoNuloException
    {
        administrador = new Administrador("Administrador", "Pepito", 0);

        // Sin criterios asociado
        CriterioDePertenencia criterioDePertenencia = null;

        String path = "./src/main/resources/csv/desastres_tecnologicos_argentina.csv";
        unaFuente = new FuenteEstatica(path);
        LectorArchivoStrategy lectorArchivo = new LectorCsvStrategy();
        unaFuente.setLector(lectorArchivo);
        unaFuente.cargarHechos();

        unaColeccion = new Coleccion("Coleccion Prueba", criterioDePertenencia ,administrador ); // Sin criterios asociodos
        unaColeccion.agregarFuente(unaFuente);
    }

    // Test 2: mostrar que se puede importar un csv correctamente
    @Test
    @DisplayName("Como persona administradora, deseo poder importar hechos desde un archivo CSV")
    public void importarHechos() {
        List<Hecho> hechosDeFuente = unaFuente.obtenerHechos();
        // hechosDeFuente.stream().forEach(hecho -> hecho.mostrar());
        Assertions.assertEquals(10000, hechosDeFuente.size());
    }
}