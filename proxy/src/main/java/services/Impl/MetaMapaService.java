package main.java.services.Impl;

import main.java.models.dtos.HechoOutputDTO;
import main.java.services.IMetaMapaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class MetaMapaService implements IMetaMapaService {
    private static final Logger logger = LoggerFactory.getLogger(main.java.services.Impl.APIService.class);


    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechosOtroMetaMapa(String baseUrl, String categoria,
                                                                String fechaReporteDesde, String fechaReporteHasta,
                                                                String fechaAcontecimientoDesde, String fechaAcontecimientoHasta,
                                                                String ubicacion) {
        logger.info("Llamando a la URL: {}/hechos", baseUrl);

        WebClient client = WebClient.builder()
                .baseUrl(baseUrl)
                .build();

        return client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/hechos")
                        .queryParam("categoria", categoria)
                        .queryParam("fechaReporteDesde", fechaReporteDesde)
                        .queryParam("fechaReporteHasta", fechaReporteHasta)
                        .queryParam("fechaAcontecimientoDesde", fechaAcontecimientoDesde)
                        .queryParam("fechaAcontecimientoHasta", fechaAcontecimientoHasta)
                        .queryParam("ubicacion", ubicacion)
                        .build())
                .retrieve()
                .bodyToFlux(HechoOutputDTO.class)
                .collectList();
    }
}
