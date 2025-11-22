package ar.edu.utn.frba.dds.metaMapa.service.viejos;
/* 
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;

@Service
public class CategoriaServiceViejo {
    // Clase deshabilitada - código comentado
    // Método stub para que compile
    public Flux<CategoriaDTO> obtenerCategorias() {
        return Flux.fromIterable(new ArrayList<>());
    }
}


import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ICategoriaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class CategoriaService implements ICategoriaService {
    private final WebClient webClient;


    public CategoriaService(
            @Value("${APIAgregacion.api.base-url}") String baseUrl
    ) {
        System.out.println("Base URL: " + baseUrl + "/categorias");
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();

    }

    @Override
    public Flux<CategoriaDTO> obtenerCategorias() {
        return webClient.get()
                .uri("/categorias")
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /categorias no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener categorías: " + response.statusCode()));
                })
                .bodyToFlux(CategoriaOutputDTO.class)
                .map(this::mapearACategoriaDTO)
                .doOnError(e -> System.err.println("Error al obtener categorías: " + e.getMessage()));
    }
    
    private CategoriaDTO mapearACategoriaDTO(CategoriaOutputDTO outputDTO) {
        return new CategoriaDTO(outputDTO.getCategoria(), outputDTO.getId());
    }
}



 */