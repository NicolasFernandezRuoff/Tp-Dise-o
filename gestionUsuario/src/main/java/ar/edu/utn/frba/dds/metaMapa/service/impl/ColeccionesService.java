package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class ColeccionesService implements IColeccionesService {
    private final WebClient webClient;

    public ColeccionesService(
            @Value("${APIAgregacion.api.base-url}") String baseUrl
    ) {
        System.out.println("Base URL: " + baseUrl + "/colecciones");
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public Flux<ColeccionDTO> obtenerColecciones() {
        return webClient.get()
                .uri("/colecciones")
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /colecciones no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener colecciones: " + response.statusCode()));
                })
                .bodyToFlux(ColeccionDTO.class)
                .doOnError(e -> System.err.println("Error al obtener colecciones: " + e.getMessage()));
    }
}