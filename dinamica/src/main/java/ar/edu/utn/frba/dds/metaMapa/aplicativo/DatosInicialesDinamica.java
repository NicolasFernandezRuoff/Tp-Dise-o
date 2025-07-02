package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import ar.edu.utn.frba.dds.metaMapa.service.IDinamicaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosInicialesDinamica implements CommandLineRunner {
    
    @Autowired
    private IDinamicaService dinamicaService;


    @Override
    public void run(String... args) {
        this.dinamicaService.pushBaseFuente(1L).subscribe();
    }

}
