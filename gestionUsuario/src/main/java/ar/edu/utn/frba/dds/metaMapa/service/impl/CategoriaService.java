package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.ICategoriaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class CategoriaService implements ICategoriaService {
    private final WebClient webClient;

    public CategoriaService(
            @Value("${APIAgregacion.api.base-url}") String baseUrl
    ) {
        System.out.println("Base URL: " + baseUrl + "/categorias");
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public Flux<CategoriaDTO> obtenerCategorias() {
        return webClient.get()
                .uri("/categorias")
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /colecciones no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener colecciones: " + response.statusCode()));
                })
                .bodyToFlux(CategoriaDTO.class)
                .doOnError(e -> System.err.println("Error al obtener colecciones: " + e.getMessage()));
    }
}

