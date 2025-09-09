package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

public class HttpAgregadorHechosAdapter implements IAdapterHechos {

    private static HttpAgregadorHechosAdapter instance;
    private final WebClient webClient;

    private HttpAgregadorHechosAdapter() {
        String baseUrl = this.loadBaseUrl(PROPERTIES_FILE);
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public static synchronized HttpAgregadorHechosAdapter getInstance() {
        if (instance == null) {
            instance = new HttpAgregadorHechosAdapter();
        }
        return instance;
    }


    @Override
    public List<Hecho> getHechos() {
        String PATH_HECHOS = "/hechos";
        return webClient.get()
                .uri(PATH_HECHOS)
                .retrieve()
                .bodyToFlux(HechoInputDTO.class)
                .map(HechoInputDTO::fromEntity)
                .collectList()
                .block();
    }
}
