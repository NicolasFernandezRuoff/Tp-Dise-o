package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public abstract class FuenteHechosAdapter {

    protected WebClient webClient;
    private static final Duration FUENTE_TIMEOUT = Duration.ofSeconds(10);

    protected FuenteHechosAdapter() {
        this.webClient = WebClient.create();
    }

    public List<HechoInputDTO> getHechos(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        try {
            this.webClient = WebClient.builder()
                    .baseUrl(baseUrl)
                    .build();

            System.out.println(baseUrl + resourcePath );

            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(resourcePath + "/hechos")
                            .queryParam("lastUpdate", lastUpdate)
                            .build())
                    .retrieve()
                    .bodyToFlux(HechoInputDTO.class)
                    .timeout(FUENTE_TIMEOUT)
                    .collectList()
                    .block(FUENTE_TIMEOUT);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener los hechos de la API", e);
        }
    }
}

