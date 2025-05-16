package services.Impl;

import models.dtos.APIResponse;
import org.springframework.beans.factory.annotation.Value;
import models.dtos.HechoOutputDTO;
import services.IAPIService;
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
        logger.info("Base URL: {}", baseUrl);
    }


    @Override
    public Mono<List<HechoOutputDTO>> buscarTodos(Integer pagina, Integer pageSize) {
       logger.info("Haciendo el get de la Pagina: " + pagina);
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("")
                        .queryParam("key", apiKey)
                        .queryParam("page", pagina)
                        .queryParam("per_page", pageSize)
                        .build())
                .retrieve()
                .bodyToMono(APIResponse.class)
                .map(APIResponse::getData);
    }
}
