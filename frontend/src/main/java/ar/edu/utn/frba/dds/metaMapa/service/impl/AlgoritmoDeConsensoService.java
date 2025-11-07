package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IAlgoritmoDeConsensoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class AlgoritmoDeConsensoService implements IAlgoritmoDeConsensoService {
    private final WebClient webClient;


    public AlgoritmoDeConsensoService(
            @Value("${APIAgregacion.api.base-url}") String baseUrl
    ) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();

    }

    @Override
    public Flux<AlgoritmoConsensoInputDTO> obtenerAlgorimoDeConsenso() {
        return webClient.get()
                .uri("/algoritmos-consenso")
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /algoritmosConsenso no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener algoritmosConsenso: " + response.statusCode()));
                })
                .bodyToFlux(AlgoritmoConsensoInputDTO.class)
                .doOnError(e -> System.err.println("Error al obtener algoritmosConsenso: " + e.getMessage()));
    }
}

