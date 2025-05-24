package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import ar.edu.utn.frba.dds.metaMapa.models.Repository.IPathRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    private IPathRepository pathRepository;

    @Override
    public void run(String... args) {
        pathRepository.guardarDiccionarioPath(1, "estatica/src/main/resources/desastres_tecnologicos_argentina.csv");
        pathRepository.guardarDiccionarioPath(2, "estatica/src/main/resources/Escenario1.csv");
    }

}
