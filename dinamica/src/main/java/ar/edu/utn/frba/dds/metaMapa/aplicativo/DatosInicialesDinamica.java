package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import ar.edu.utn.frba.dds.metaMapa.service.IDinamicaService;
import ar.edu.utn.frba.dds.metaMapa.services.port.AgregacionPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosInicialesDinamica implements CommandLineRunner {

    private AgregacionPort webClientAgregacion;
    private Long idDinamica;

    public DatosInicialesDinamica (AgregacionPort webClientAgregacion, @Value("${id.dinamica}") String idDinamica) {
        this.webClientAgregacion = webClientAgregacion;
        this.idDinamica = Long.parseLong(idDinamica);
    }

    @Override
    public void run(String... args) {
        this.webClientAgregacion.registrarFuente(idDinamica).subscribe();
    }

}