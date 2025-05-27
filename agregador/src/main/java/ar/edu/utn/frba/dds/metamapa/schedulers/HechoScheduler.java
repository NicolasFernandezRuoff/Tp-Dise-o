package ar.edu.utn.frba.dds.metaMapa.schedulers;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class HechoScheduler {
    private final long TIEMPO_ACTUALIZACION = 1000 * 60 * 60;
    private static final Logger logger = LoggerFactory.getLogger(HechoScheduler.class);
    private final IAgregacionService agregacionService;

    public HechoScheduler(IAgregacionService agregacionService) {
        this.agregacionService = agregacionService;
    }

    @Scheduled(fixedRate = TIEMPO_ACTUALIZACION) // Cada 1h
    public void actualizarHechos() {
        agregacionService.actualizarHechosModificados()
                .doOnSuccess( v -> logger.info("Actualizacion de hechos con exito"))
                .doOnError(e -> logger.error("Error en la actualizacion de hechos: {}", e.getMessage()))
                .subscribe();
    }
}