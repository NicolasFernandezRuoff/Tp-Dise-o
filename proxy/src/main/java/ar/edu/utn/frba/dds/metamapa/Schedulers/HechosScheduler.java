package ar.edu.utn.frba.dds.metaMapa.schedulers;


import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;



@Component
public class HechosScheduler {
    private static final Logger logger = LoggerFactory.getLogger(HechosScheduler.class);
    private final IAPIService apiService;

    public HechosScheduler(IAPIService apiService) {
        this.apiService = apiService;
    }
    //cron = "* 2 * * * *"

    private final int tiempoDeRepeticion = 1000 * 60 * 3;
    //@Scheduled(fixedRate = 60000)
    @Scheduled(fixedRate = tiempoDeRepeticion) // cata 0s 30m 0h 0d 0m 0dw
    public void actualizarHechos() {
        System.out.println("Actualizando Hechos en api/proxy");
        apiService.actualizarHechos(1L,1,100)
                .doOnSuccess(v -> logger.info("Actualización de los hechos de la api CATEDRA completada"))
                .doOnError(e -> logger.error("Error en la actualización de hechos en la api: {}", e.getMessage()))
                .subscribe();
    }

}
