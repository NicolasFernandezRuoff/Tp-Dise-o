package ar.edu.utn.frba.dds.metamapa.aplicativo;

import ar.edu.utn.frba.dds.metamapa.Models.Repository.IPathRepository;
import ar.edu.utn.frba.dds.metamapa.Models.Utils.IdGenerador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    private IPathRepository pathRepository;

    @Override
    public void run(String... args) {
        pathRepository.guardarDiccionarioPath(IdGenerador.generarFuenteId(), "estatica/src/main/resources/desastres_tecnologicos_argentina.csv");
        pathRepository.guardarDiccionarioPath(IdGenerador.generarFuenteId(), "estatica/src/main/resources/Escenario1.csv");
    }

}
