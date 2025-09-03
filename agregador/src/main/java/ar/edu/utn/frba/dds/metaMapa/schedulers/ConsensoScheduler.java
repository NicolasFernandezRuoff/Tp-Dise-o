package ar.edu.utn.frba.dds.metaMapa.schedulers;

import ar.edu.utn.frba.dds.metaMapa.models.repositories.IConsensoExecutionFlagRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IConsensoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ConsensoScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ConsensoScheduler.class);

    private final IConsensoService consensoService;
    private final IConsensoExecutionFlagRepository flagRepository;

    public ConsensoScheduler(IConsensoService consensoService, 
                           IConsensoExecutionFlagRepository flagRepository) {
        this.consensoService = consensoService;
        this.flagRepository = flagRepository;
    }

    /**
     * Ejecuta el algoritmo de consenso para todas las colecciones
     * Se ejecuta cada día a las 2:00 AM (cron: 0 0 2 * * *)
     * Solo ejecuta si hay un flag activo solicitando la ejecución
     */
    @Scheduled(fixedRate = 15000)
    public void ejecutarConsensoDiario() {
        logger.info("Verificando si hay ejecución de consenso pendiente...");

        flagRepository.isPendingExecution()
                .subscribe(isPending -> {
                    if (isPending) {
                        logger.info("Ejecución de consenso pendiente encontrada. Iniciando proceso...");
                        
                        // Marcar como ejecutando
                        flagRepository.getExecutionFlag()
                                .doOnNext(flag -> flag.markAsExecuting())
                                .flatMap(flagRepository::updateExecutionFlag)
                                .subscribe();
                        
                        // Ejecutar consenso usando la función original
                        consensoService.ejecutarConsensoParaTodasLasColecciones()
                                .doOnSuccess(v -> {
                                    logger.info("Consenso ejecutado exitosamente");
                                    // Marcar como completado
                                    flagRepository.getExecutionFlag()
                                            .doOnNext(flag -> flag.markAsCompleted())
                                            .flatMap(flagRepository::updateExecutionFlag)
                                            .subscribe();
                                })
                                .doOnError(error -> {
                                    logger.error("Error ejecutando consenso: {}", error.getMessage());
                                    // Marcar como error
                                    flagRepository.getExecutionFlag()
                                            .doOnNext(flag -> flag.markAsError(error.getMessage()))
                                            .flatMap(flagRepository::updateExecutionFlag)
                                            .subscribe();
                                })
                                .subscribe();
                    } else {
                        logger.info("No hay ejecución de consenso pendiente");
                    }
                });
    }
}
