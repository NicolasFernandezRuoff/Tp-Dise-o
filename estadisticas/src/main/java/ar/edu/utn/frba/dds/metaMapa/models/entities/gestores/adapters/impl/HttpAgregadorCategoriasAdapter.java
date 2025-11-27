package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterCategorias;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;

public class HttpAgregadorCategoriasAdapter implements IAdapterCategorias {
    private static HttpAgregadorCategoriasAdapter instance;
    private final WebClient webClient;

    private HttpAgregadorCategoriasAdapter() {
        String baseUrl = this.loadBaseUrl(PROPERTY);
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        // AUMENTAR LÍMITE: De 256KB a 16MB (o lo que necesites)
                        .maxInMemorySize(16 * 1024 * 1024))
                .build();
    }

    public static synchronized HttpAgregadorCategoriasAdapter getInstance() {
        if (instance == null) {
            instance = new HttpAgregadorCategoriasAdapter();
        }
        return instance;
    }

    @Override
    public List<Categoria> getCategorias() {
        String PATH_CATEGORIAS = "/categorias";
        return webClient.get()
                .uri(PATH_CATEGORIAS)
                .retrieve()
                .bodyToFlux(CategoriaInputDTO.class)
                .map(CategoriaInputDTO::fromEntity)
                .collectList()
                .block();
    }
}
