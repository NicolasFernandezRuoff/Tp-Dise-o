package ar.edu.utn.frba.dds.metaMapa.schedulers;

import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IRefrescoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RefrescoScheduler {
    private final long MILISEGUNDOS_ACTUALIZACION = 1000;
    private final long SEGUNDOS_ACTUALIZACION = 60; // 1 hora
    private static final Logger logger = LoggerFactory.getLogger(RefrescoScheduler.class);
    private final IRefrescoService refrescoService;

    public RefrescoScheduler(IRefrescoService refrescoService) {
        this.refrescoService = refrescoService;
    }

//    @Scheduled(fixedRate = MILISEGUNDOS_ACTUALIZACION * SEGUNDOS_ACTUALIZACION) // Cada 1h
//    public void actualizarHechos() {
//        refrescoService.refreshAllHechos()
//                .doOnSuccess( v -> logger.info("[Agregación.RefrescoScheduler]¡Refresco de colección terminado!"))
//                .doOnError(e -> logger.error("[Agregación.RefrescoScheduler]Error en la actualizacion de hechos: {}", e.getMessage()))
//                .subscribe();
//    }


    @Scheduled(fixedDelay = MILISEGUNDOS_ACTUALIZACION * SEGUNDOS_ACTUALIZACION)
    public void actualizarHechos() {
        logger.info("[Agregación.RefrescoScheduler] Iniciando refresco de hechos...");

        try {
            refrescoService.refreshAllHechos()
                    .doOnSuccess(v -> logger.info("[Agregación.RefrescoScheduler] ¡Refresco terminado con éxito!"))
                    .doOnError(e -> logger.error("[Agregación.RefrescoScheduler] Error: {}", e.getMessage()))
                    .block();

        } catch (Exception e) {
            logger.error("[Agregación.RefrescoScheduler] Excepción capturada en el scheduler", e);
        }
    }
}