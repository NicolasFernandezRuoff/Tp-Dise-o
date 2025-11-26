package ar.edu.utn.frba.dds.metaMapa.schedulers;


import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IProxyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@DependsOn("datosInicialesProxy") // asegura que las fuentes estén cargadas
public class HechosScheduler {
    private static final Logger logger = LoggerFactory.getLogger(HechosScheduler.class);
    private final IProxyService proxyService;

    public HechosScheduler(IProxyService proxyService) {
        this.proxyService = proxyService;
    }

    private final int tiempoDeRepeticion = 1000 * 60 * 3;

    @Scheduled(fixedRate = tiempoDeRepeticion, initialDelay = 5000)
    public void actualizarHechos() {
        logger.info("[Proxy.HechosScheduler] Obteniendo hechos...");
        HechoFiltroDTO filtro = new HechoFiltroDTO();
        filtro.setId(1L);
        filtro.setPagina(1);
        filtro.setPageSize(100);

        proxyService.actualizarHechos(filtro)
                .doOnSuccess(v -> logger.info("[Proxy.HechosScheduler] Actualización de los hechos de la API completada"))
                .doOnError(e -> logger.error("[Proxy.HechosScheduler] Error en la actualización de hechos: {}", e.getMessage()))
                .subscribe();
    }
}
