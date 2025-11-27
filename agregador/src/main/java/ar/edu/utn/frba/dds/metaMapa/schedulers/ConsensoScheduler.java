package ar.edu.utn.frba.dds.metaMapa.schedulers;

import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IConsensoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ConsensoScheduler {
    private static final Logger logger = LoggerFactory.getLogger(ConsensoScheduler.class);

    private final IConsensoService consensoService;

    public ConsensoScheduler(IConsensoService consensoService) {
        this.consensoService = consensoService;
    }

    /**
     * Ejecuta el algoritmo de consenso para todas las colecciones
     * Se ejecuta cada día a las 2:00 AM (cron: 0 0 2 * * *)
     * Cada colección usa su algoritmo de consenso actual configurado
     */
    @Scheduled(fixedRate = 50000)
    public void ejecutarConsensoDiario() {
        logger.info("[Agregación.Consenso] Iniciando ejecución programada de consenso para todas las colecciones (2:00 AM)");

        consensoService.ejecutarConsensoParaTodasLasColecciones()
                .doOnSuccess(v -> logger.info("[Agregación.Consenso] Consenso diario ejecutado exitosamente para todas las colecciones"))
                .doOnError(error -> logger.error("[Agregación.Consenso] Error al ejecutar consenso diario: {}", error.getMessage()))
                .subscribe();
    }
}
