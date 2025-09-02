package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdGenerador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    private IEstaticaService estaticaService;

    @Override
    public void run(String... args) throws ArchivoInvalidoException {
        //estaticaService.pushBaseFuente(IdGenerador.generarFuenteId(), "estatica/src/main/resources/desastres_tecnologicos_argentina.csv").subscribe();
        //estaticaService.pushBaseFuente(IdGenerador.generarFuenteId(), "estatica/src/main/resources/Escenario1.csv").subscribe();

//        estaticaService.pushBaseFuente(IdGenerador.generarFuenteId(), "estatica/src/main/resources/accidente_prueba_3.csv").subscribe();
//        estaticaService.pushBaseFuente(IdGenerador.generarFuenteId(), "estatica/src/main/resources/accidentes_prueba_2.csv").subscribe();
//        estaticaService.pushBaseFuente(IdGenerador.generarFuenteId(), "estatica/src/main/resources/accidentes_pruebas.csv").subscribe();
    }
}