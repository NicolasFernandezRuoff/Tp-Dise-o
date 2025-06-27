package ar.edu.utn.frba.dds.metaMapa.schedulers;

import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IConsensoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ConsensoScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(ConsensoScheduler.class);
    
    private final IConsensoService consensoService;
    
    @Autowired
    public ConsensoScheduler(IConsensoService consensoService) {
        this.consensoService = consensoService;
    }
    
    /**
     * Ejecuta el consenso todos los días a las 2:00 AM (horario de baja carga)
     * Cron: segundo minuto hora día mes día_semana
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void ejecutarConsensoDiario() {
        logger.info("Iniciando ejecución programada de consenso diario");
        
        consensoService.ejecutarConsensoParaTodasLasColecciones()
                .subscribe(
                        () -> logger.info("Consenso diario ejecutado exitosamente"),
                        error -> logger.error("Error en consenso diario: {}", error.getMessage())
                );
    }
