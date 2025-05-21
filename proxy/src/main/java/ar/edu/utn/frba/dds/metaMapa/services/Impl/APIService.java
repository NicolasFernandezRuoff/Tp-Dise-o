package ar.edu.utn.frba.dds.metaMapa.services.Impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.APIResponse;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.WebErrorHandler;
import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;


@Service
public class APIService implements IAPIService {
    private static final Logger logger = LoggerFactory.getLogger(APIService.class);
    private final String apiKey;
    private final WebClient webClient;

    public APIService(
            @Value("${APICatedra.api.key}") String apiKey,
            @Value("${APICatedra.api.base-url}") String baseUrl){
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        logger.info("API Key cargada: {}", apiKey != null ? "[CARGADA]" : "[NULL]");
        System.out.println("API Key cargada: " + apiKey != null ? apiKey : "[NULL]");
        logger.info("Base URL: {}", baseUrl);
    }


    @Override
    public Mono<List<HechoOutputDTO>> buscarTodos(Integer pagina, Integer pageSize) {
        logger.info("Haciendo el get de la Pagina: " + pagina);
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("")
                        .queryParam("page", pagina)
                        .queryParam("per_page", pageSize)
                        .build())
                .header("Authorization", "Bearer " + apiKey)
                .retrieve()
                .bodyToMono(APIResponse.class)
                .map(APIResponse::getData)
                .doOnError(WebErrorHandler :: onErrorResume);
    }
}
