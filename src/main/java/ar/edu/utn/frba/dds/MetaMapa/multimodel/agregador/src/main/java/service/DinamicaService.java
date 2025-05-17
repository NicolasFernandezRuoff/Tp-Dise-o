package service;

import lombok.Value;
import org.springframework.web.reactive.function.client.WebClient;

public class DinamicaService {
    private WebClient webClient;

//    public DinamicaService(WebClient webClient) {
//        this.webClient = WebClient.builder().baseUrl(rutaApi).build();
//    }
}