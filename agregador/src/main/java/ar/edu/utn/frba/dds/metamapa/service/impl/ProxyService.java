package ar.edu.utn.frba.dds.metamapa.service.impl;

import ar.edu.utn.frba.dds.metamapa.Models.dtos.HechosExternJSON;
import ar.edu.utn.frba.dds.metamapa.service.IExternService;
import models.dtos.HechoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.List;

@Service
public class ProxyService implements IExternService {
    private WebClient webClient;

    public ProxyService(WebClient.Builder webClientBuilder, @Value("${api.proxy.url}") String urlApi) {
        webClient = webClientBuilder.baseUrl(urlApi).build();
    }

    public Mono<List<HechoDTO>> obtenerHechos() {
        return webClient.get()
                .uri("/proxy/api/hechos") // ToDo: en un .env seria ideal
                .retrieve() // Ejecuta la request
                .bodyToMono(HechosExternJSON.class) // Convierte el JSON recepcionado en una instancia de HechosExternJSON
                .map(HechosExternJSON :: getHechosDTO); // Extrae la lista de hechosDTO de HechosExternJSON
    }
}
